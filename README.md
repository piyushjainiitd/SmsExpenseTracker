# SMS Expense Tracker
Reads bank/UPI/card SMS, extracts amount + merchant, shows monthly spent/received. All data stays on the phone.

## Get the APK (no Android Studio needed)
1. Create a new GitHub repo, upload all files of this folder (keep the .github folder).
2. Open the Actions tab > "Build APK" > latest run > Artifacts > download SmsExpenseTracker-apk.
3. Unzip, copy app-debug.apk to your phone, allow "install unknown apps", install.

## Or build locally
Open in Android Studio and Run, or: gradle assembleDebug
