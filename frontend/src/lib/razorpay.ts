import { post } from "./api";
import type { OrderResponse } from "./types";

declare global { interface Window { Razorpay?: new (opts: Record<string, unknown>) => { open: () => void } } }

function loadScript(): Promise<boolean> {
  return new Promise((resolve) => {
    if (window.Razorpay) return resolve(true);
    const s = document.createElement("script");
    s.src = "https://checkout.razorpay.com/v1/checkout.js";
    s.onload = () => resolve(true);
    s.onerror = () => resolve(false);
    document.body.appendChild(s);
  });
}

/** Creates an order, opens Razorpay Checkout, and verifies the payment with the backend. */
export async function payForBooking(bookingId: string, amount: number, prefill: { name: string; email: string }): Promise<void> {
  if (!(await loadScript())) throw new Error("Could not load the payment window. Check your connection.");
  const order = await post<OrderResponse>("/payments/orders", { bookingId, amount });

  await new Promise<void>((resolve, reject) => {
    const rzp = new window.Razorpay!({
      key: order.razorpayKeyId,
      order_id: order.razorpayOrderId,
      amount: Math.round(order.amount * 100), // backend stores rupees, Razorpay wants paise
      currency: order.currency,
      name: "EventHub India",
      prefill,
      handler: async (resp: { razorpay_order_id: string; razorpay_payment_id: string; razorpay_signature: string }) => {
        try {
          await post("/payments/verify", {
            razorpayOrderId: resp.razorpay_order_id,
            razorpayPaymentId: resp.razorpay_payment_id,
            razorpaySignature: resp.razorpay_signature,
          });
          resolve();
        } catch (e) { reject(e); }
      },
      modal: { ondismiss: () => reject(new Error("Payment window closed before completing.")) },
    });
    rzp.open();
  });
}
