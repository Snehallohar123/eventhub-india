# rate-limiting-increment

Closes the last item on the SECURITY checklist: rate limiting on
`/auth/login`, `/auth/register`, `/auth/otp/request`, `/auth/otp/verify`,
`/auth/refresh`, and `/payments/webhook`.

## What it is

`RateLimitFilter` — a servlet filter (same style as `JwtAuthFilter`) that
does fixed-window counting in Redis: `INCR` a key per (method, path,
client IP), `EXPIRE` it on the first hit of the window, reject with
`429 Too Many Requests` once the count exceeds the limit. Returns a
`Retry-After` header and the same `ApiResponse` envelope every other
endpoint uses.

No new dependency: `spring-boot-starter-data-redis` is already in your
`pom.xml` and Redis host/port is already configured in
`application-dev.yml` — your own Phase 1 SRS (section 2) already named
"rate-limiting counters" as one of Redis's planned jobs, so this uses
Redis exactly as originally scoped rather than adding e.g. Bucket4j.

Default limits (all overridable via `application.yml`, see below —
none of these need to change to work, they're just tunable):

| Endpoint | Limit |
|---|---|
| `POST /auth/login` | 5 / 60s |
| `POST /auth/register` | 5 / 10 min |
| `POST /auth/otp/request` | 3 / 5 min (SMS costs money — this one matters most) |
| `POST /auth/otp/verify` | 5 / 5 min (stops brute-forcing a 6-digit OTP) |
| `POST /auth/refresh` | 10 / 60s |
| `POST /payments/webhook` | 60 / 60s |

## Files changed

- **New:** `RateLimitRule.java`, `RateLimitFilter.java`
- **Overwritten:** `SecurityConfig.java` — added the `RateLimitFilter`
  bean as a constructor dependency and one line:
  `.addFilterBefore(rateLimitFilter, UsernamePasswordAuthenticationFilter.class)`,
  placed so it runs *before* `JwtAuthFilter` (reject abusive traffic
  before spending effort parsing a JWT). I diffed this against your
  most recent `SecurityConfig.java` (from the chat/notification
  increments) before writing it — the only content is the addition,
  nothing else changed.

## One deliberate scope decision

This is IP-based, not per-phone-number or per-account. A filter can't
cheaply inspect the request body (it'd need to buffer and re-wrap the
input stream) to rate-limit by the phone number in an OTP request, so
IP is the practical first line of defense here. If someone routes OTP
abuse through many IPs targeting one phone number, that needs a
second, service-layer check (e.g. count OTP sends per phone in
`otp_verifications` or a Redis key keyed by phone) — flag it if you
want that added; it's a small follow-up once this is in.

## Note on `X-Forwarded-For`

The filter trusts `X-Forwarded-For`'s first entry, since your Phase 1
architecture (SRS 5.1) puts Nginx in front of this app. If you ever
expose this service directly to the internet without a reverse proxy
in front, that header becomes spoofable (anyone can claim any IP) and
you should switch to `request.getRemoteAddr()` only, or configure
`server.forward-headers-strategy=native` and only trust it from your
actual proxy.

## Also worth doing in Phase 5

Nginx-level `limit_req` is still worth configuring when you get to
Docker/deployment — it rejects abusive traffic before it even reaches
the JVM, which is cheaper than this filter and a second independent
layer if one gets misconfigured. This increment doesn't block that;
they're complementary.

## Optional application.yml additions

Not required — defaults above apply automatically — but if you want
these tunable per environment:

```yaml
app:
  rate-limit:
    enabled: true
    login:        { max-requests: 5,  window-seconds: 60 }
    register:     { max-requests: 5,  window-seconds: 600 }
    otp-request:  { max-requests: 3,  window-seconds: 300 }
    otp-verify:   { max-requests: 5,  window-seconds: 300 }
    refresh:      { max-requests: 10, window-seconds: 60 }
    webhook:      { max-requests: 60, window-seconds: 60 }
```

## Install

Unzip on top of the backend repo root. Make sure Redis is actually
running locally (`redis-server`, or `docker run -p 6379:6379 redis`) —
`application-dev.yml` already points at `localhost:6379`, but nothing
in your uploaded increments starts it for you.
