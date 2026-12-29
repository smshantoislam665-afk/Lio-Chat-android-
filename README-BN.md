# LIO CHAT — Android Starter

এটি প্রাথমিক Android source project; APK নয় এবং সম্পূর্ণ chat application-ও নয়।

## Firebase
1. Firebase Console থেকে Android app `com.liochat.app`-এর `google-services.json` নাও।
2. ফাইলটি `app/google-services.json`-এ রাখো।
3. Authentication > Sign-in method > Phone চালু করো।
4. Phone settings-এ SMS region policy-তে Bangladesh অনুমোদন করো।
5. বাস্তব OTP পরীক্ষার আগে Firebase Console-এ SHA fingerprints যোগ করো এবং test phone number ব্যবহার করে পরীক্ষা করো।

## Cloud build
GitHub repository-তে এই ফাইলগুলো আপলোড করো। `app/google-services.json` ফাইলটিও যোগ করতে হবে। GitHub Actions থেকে Android Debug APK workflow চালাও।

## এখনো বাকি
Firestore Security Rules, Profile editor, Profile photo upload, one-to-one chat, groups, message sync এবং production security এখনো সম্পন্ন বা পরীক্ষিত নয়। Firebase SMS-এর usage limit/charges থাকতে পারে।
