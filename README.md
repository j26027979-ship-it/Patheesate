# ပတီးစိတ် Android App

Android Studio project (Kotlin + Jetpack Compose).

## Features
- ပတီးပုံစံ၊ ကောင်တာ၊ နှစ်မျိုးလုံး mode
- ၂၇ / ၅၄ / ၁၀၈ လုံး ရွေးချယ်နိုင်ခြင်း
- စေ့တစ်လုံးနှိပ်တိုင်း ရေတွက်ခြင်း၊ ပတ်ပြည့်လျှင် ပတ်ရေတိုးခြင်း
- နောက်ဆုံးရေတွက်မှုကို ဖုန်းထဲတွင် သိမ်းထားခြင်း
- Reset
- ပတီးစေ့များကို သစ်သားအရောင်အလင်းအမှောင်ဖြင့် ပိုမိုသဘာဝကျအောင် ပြင်ဆင်ထားခြင်း
- ပတီးခေါင်းနှင့် အဆွဲကြိုးပုံစံ ထည့်သွင်းထားခြင်း

## APK ထုတ်ရန်
1. Android Studio တွင် project folder ကို Open လုပ်ပါ။
2. Gradle sync ပြီးအောင် စောင့်ပါ။
3. Build > Build Bundle(s) / APK(s) > Build APK(s) ကိုနှိပ်ပါ။
4. APK ကို `app/build/outputs/apk/debug/app-debug.apk` တွင် ရနိုင်ပါမည်။

မှတ်ချက်: ဤနေရာတွင် Android SDK/Gradle build ပတ်ဝန်းကျင် မရှိသဖြင့် APK binary ကို မထုတ်ထားပါ။ Source project ကို Android Studio ဖြင့် build လုပ်နိုင်သည်။

## Build APK using GitHub Actions (phone-only workflow)
1. Extract this ZIP on your phone.
2. Create a new GitHub repository.
3. Upload the CONTENTS of this folder to the repository root (including the hidden `.github` folder and its workflow file).
4. Open the repository's Actions tab. Run "Build PatheeSate APK" (or wait for the push build).
5. When the workflow succeeds, open the run and download the `PatheeSate-debug-apk` artifact. Extract it to get `app-debug.apk`.
