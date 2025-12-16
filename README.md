
# Safebooru mobile api
A lightweight and simple andoird application that allow you to browse image using safebooru api (this is just a collegue project expect bug)

---
# 📙 Requirements
- Android studio (latest version recommended)
- Android SDK 24+ 
- Internet connection

# 🚀 How to run 
1. clone the project
```bash
git clone https://github.com/wanaxel/safebooru-mobile-api.git
```
2. Open the project in Android studio
3. Allow gradle to sync 
4. Buil and run 
(note that you need to setup database for its to work)

# 🛢️ Simple database setup ( i use firebase as an example)
### Step 1: Create firebase project
1. Go to https://console.firebase.google.com/
2. Click "Add project" (or "Create a project")
3. Enter project name: (add as you want or keep it the same)
4. Click Continue
5. Click Create project and done
### Step 2: Add Android App to Firebase
1. On the Firebase project homepage click the android icon
2. Fill in the form (make sure the package name is com.example.safebooruwallpaper)
3. Click Register app
4. Download the google-services.json (this gonna be put in the app android studio file root)
5. Click Next, then Next, then Continue to console
### Step 3: Enable Firebase Realtime Database
1. In the left sidebar, click "Build" → "Realtime Database"
2. Click "Create Database"
3. Choose location 
4. Select "Start in test mode" 
5. Click Enable and done

# 🖼️ Showcase
<img width="444" height="948" alt="image" src="https://github.com/user-attachments/assets/8ad11021-d2f5-4250-81f2-7f5b2dac9671" />
<img width="449" height="944" alt="image" src="https://github.com/user-attachments/assets/faf726a6-0b83-4eb2-b11f-22cd6283338a" />


