🌾 AgroMart – Farmer & Buyer Android App

AgroMart is an Android application built to connect Farmers and Buyers on a single platform.
Farmers can upload products with images, and buyers can view, order, and purchase them through the app.
All data is stored in Firebase Realtime Database.

🚀 Features
👨‍🌾 For Farmers

Register & Login

Add Products (with images encoded in Base64)

View New Orders

Move Completed Orders to Order History

Dashboard Sidebar

🛒 For Users / Buyers

Register & Login

Browse all Products

Place Orders

Smooth UI & Real-time updates

🔥 Tech Stack

Android (Java)

Firebase Realtime Database

Firebase Authentication (Mobile+Password)

Material UI Components

RecyclerView + Adapters

📂 Firebase Database Structure
Users
Farmers
Products
Orders
OrdersHistory


Each node contains structured JSON data as per models like:

Product

Order

NewOrderModel

🏗️ Project Setup
1. Clone the Repository
git clone https://github.com/yourusername/AgroMart.git

2. Open in Android Studio
3. Add google-services.json

Firebase → Project Settings → Add App → Download google-services.json
Place it in:

/app/google-services.json

4. Add Firebase Gradle Plugin

(Already added in project)
<img width="317" height="680" alt="image" src="https://github.com/user-attachments/assets/2910c3a9-b527-4812-b4c7-9256649be6f2" />
<img width="260" height="563" alt="image" src="https://github.com/user-attachments/assets/17cc83a7-e2dd-447b-a897-474e5452f3e2" />
<img width="257" height="570" alt="image" src="https://github.com/user-attachments/assets/aed394b9-03a0-4a3b-9b21-ec31bdcd852e" />



🤝 Contributing

Pull requests are welcome.
For major changes, please open an issue first to discuss what you'd like to change.

📄 License

This project is open-source under the MIT License.

⭐ Support

If you like this project, give it a star ⭐ on GitHub!
