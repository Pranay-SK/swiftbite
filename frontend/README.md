# SwiftBite Frontend (JavaScript)

React + Vite frontend with landing page, login/register, restaurant listing, menu, cart/checkout (COD), customer orders/profile, restaurant-owner dashboard, admin restaurant approval, and delivery-partner dashboard. Responsive CSS is included.

## Install
Extract the contents so `package.json` is directly inside `D:\swiftbite\frontend`, then run:

```powershell
cd D:\swiftbite\frontend
npm install
npm run dev
```

Open http://localhost:5173. Check production compilation with `npm run build`.

Default API base is `http://localhost:8080` (API Gateway). Copy `.env.example` to `.env` to override `VITE_API_BASE_URL`. Restart Vite after changing it.

## Backend integration notes
The app uses the known SwiftBite API paths. Add gateway routes for `/api/restaurants/**` -> RESTAURANT-SERVICE, `/api/orders/**` -> ORDER-SERVICE, `/api/delivery/**` -> DELIVERY-SERVICE, and the specific delivery admin paths `/api/admin/delivery-partners/**` and `/api/admin/delivery-assignments/**` -> DELIVERY-SERVICE. Put these specific routes before any general `/api/admin/**` route because Order and Delivery services both use admin paths. Keep existing auth/profile/user/menu routes.

Two GET paths may need alignment with the controllers in your repository: owner dashboard currently calls `GET /api/orders/restaurant/my`; delivery dashboard calls `GET /api/delivery/assignments/my`. If those exact endpoints do not exist, change the paths to the actual partner/restaurant-scoped GET mappings or add those endpoints. Admin delivery-partner pending list is not assumed; the admin page includes the verification endpoint guidance.

Login expects a JWT in `token`, `accessToken`, or `jwt` and a `role` field. Adjust `src/context/AuthContext.jsx` if your actual response uses different field names. Razorpay SDK checkout is not wired; COD is the ready checkout path. No secrets or DB credentials are included.
