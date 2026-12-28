// Shapes mirror the Spring Boot DTOs (see the backend increments).
export interface ApiEnvelope<T> { success: boolean; message: string; data: T; timestamp: string }
export interface PageResult<T> { content: T[]; totalElements: number; totalPages: number; number: number; size: number }

export interface AuthUser { userId: string; fullName: string; email: string; roles: string[] }
export interface AuthResponse extends AuthUser { accessToken: string; refreshToken: string; expiresInMs: number }

export interface EventCategory { id: string; name: string; slug: string; iconUrl?: string }
export interface Service { id: string; name: string; slug: string; eventCategoryIds: string[] }
export interface City { id: string; name: string; stateId: string; stateName: string }

export interface VendorSearchResult {
  id: string; businessName: string; cityName: string | null; avgRating: number | null;
  totalReviews: number; verificationStatus: string; coverImageUrl: string | null; startingPrice: number | null;
}
export interface VendorProfile {
  id: string; businessName: string; cityId: string | null; cityName: string | null; address: string | null;
  verificationStatus: string; avgRating: number | null; totalReviews: number;
}
export interface Listing { id: string; vendorServiceId: string; title: string; description?: string; basePrice: number; priceUnit: string; active: boolean }
export interface VendorPackage { id: string; name: string; description?: string; totalPrice: number; items: { listingTitle: string; quantity: number }[] }
export interface Review { id: string; customerName: string; rating: number; comment: string; createdAt: string }

export interface BookingItem { vendorListingId: string | null; vendorPackageId: string | null; title: string; quantity: number; unitPrice: number; subtotal: number }
export interface Booking {
  id: string; customerName: string; vendorId: string; vendorBusinessName: string; eventCategoryName: string | null;
  eventDate: string; cityName: string | null; status: string; totalAmount: number; advanceAmount: number | null;
  notes: string | null; items: BookingItem[]; vendorPayoutAmount?: number | null;
}
export interface OrderResponse { razorpayOrderId: string; razorpayKeyId: string; amount: number; currency: string }

export interface WishlistEntry { id: string; vendorId: string; vendorBusinessName: string; cityName: string | null; avgRating: number | null; verified: boolean }

export interface BudgetLine { categoryLabel: string; percentOfBudget: number; suggestedAmount: number; perGuestAmount: number | null }
export interface Milestone { task: string; targetDate: string; overdue: boolean }
export interface RecommendedVendor { vendorId: string; businessName: string; cityName: string | null; avgRating: number | null; totalReviews: number; verified: boolean; matchScore: number }
export interface GeneratedPlan {
  createdPlanId: string | null;
  budgetEstimate: { profileUsed: string; lines: BudgetLine[] };
  timeline: { profileUsed: string; milestones: Milestone[] };
  topVendors: RecommendedVendor[];
}
export interface PlanSummary { id: string; title: string | null; eventCategoryName: string; cityName: string | null; eventDate: string; budgetTotal: number | null; daysUntilEvent: number }

export interface BlogPost { id: string; slug: string; title: string; content: string; coverImage: string | null; authorName: string; publishedAt: string | null }
export interface Faq { id: string; question: string; answer: string }
export interface PendingVendor { id: string; businessName: string; cityName?: string | null; gstNumber?: string | null; panNumber?: string | null }
