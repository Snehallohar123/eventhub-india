# EventHub India — frontend (Phase 3, first increment)

Next.js 14 (App Router) + TypeScript + Tailwind + i18next. Talks to your Spring Boot API.

## Run it

1. Backend running (it logged port 8081) with Postgres and Redis up. CORS already allows `http://localhost:3000`.
2. In this folder:
   ```
   npm install
   copy .env.local.example .env.local      (PowerShell; use cp on Mac/Linux)
   npm run dev
   ```
3. Open http://localhost:3000. If your backend isn't on 8081, edit `NEXT_PUBLIC_API_URL` in `.env.local`.

Fonts (Bricolage Grotesque, Hind) are fetched from Google Fonts by `next/font` at build/dev time, so the first run needs internet.

## What's built

| Area | Pages |
|---|---|
| Public | Home (search by service + city, event types, top vendors), Search (filters, sort, paging, compare up to 4), Compare, Vendor detail (services, packages, reviews, booking request, save), Blog, Blog post, FAQ |
| Auth | Register (customer or vendor), Sign in. Tokens refresh automatically; role decides where you land |
| Customer | My bookings (cancel, pay via Razorpay, review after completion), Saved vendors, Event planner (budget split, timeline, vendor shortlist, saved plans) |
| Vendor | Vendor desk: business registration, services you offer, price list, accept/decline/complete bookings |
| Admin | Approve/reject vendors, set default commission |

Cross-cutting: light/dark mode (no flash on load), language switcher (English, Hindi, Marathi), responsive layout, keyboard focus styles, reduced-motion respected.

## What is NOT built yet (still Phase 3 work)

- Chat UI (backend has REST + WebSocket), notifications UI
- Planner sub-tools: guest list, budget items, expense tracker screens (backend endpoints exist; the planner page only generates and lists plans)
- Vendor: media upload, availability calendar, package builder, KYC document upload, payouts/analytics
- Admin: users, tickets, categories/cities/services management, CMS editor; Super Admin pages
- Login by phone OTP / Google, invoice download, About/Contact/Privacy/Terms/404 pages
- Translations cover navigation, home, search and auth labels. Other pages are English only. 6 of the 9 languages are not added yet

## Things to know

- **Not yet run against your live backend.** I type-checked and production-built it (15 routes, no errors), but never ran it together with your API. Field names come from your DTO classes. These are the spots most likely to need a tweak if something looks empty: `/reviews/vendor/{id}`, `/bookings/mine`, `/admin/vendors/pending` (array vs page, handled; field names assumed), `GET /admin/config/commission` response, and the `reason` body for reject.
- **Prices on cards show "Price on request"** because the backend search never fills `startingPrice` (it returns null). Fixing that is a backend change.
- **Commission fields:** the customer booking response currently includes them (audit finding #4). This UI never displays them to customers, but they are still in the API response.
- **Payments:** amounts are sent in rupees and multiplied by 100 for Razorpay Checkout. Use Razorpay test keys.
- **Tokens are in localStorage**, which an XSS bug could read. Fine for development; for production move the refresh token to an httpOnly cookie.
- Blog and FAQ content is rendered as plain text on purpose (no HTML injection).
