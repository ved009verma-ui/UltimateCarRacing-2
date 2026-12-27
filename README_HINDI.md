# Ultimate Car Racing (Android)

यह Android Studio / GitHub Actions के लिए APK-buildable source project है।

## गेम में क्या है
- Landscape mode, OpenGL ES 2.0 आधारित lightweight pseudo-3D racing view
- Traffic Racing: ट्रैफिक कारों से बचें
- AI Competition: कंप्यूटर कारों के साथ रेस करें
- Left / Right steering, Nitro, Pause, score और crash के बाद restart
- Offline gameplay; कोई login या internet permission नहीं

## APK कैसे बनाएँ (मोबाइल से GitHub पर)
1. इस ZIP को extract करें और इसके अंदर की सभी फाइलें अपने GitHub repository के root में upload करें।
2. GitHub में Actions tab खोलें। `Build Android APK` workflow चुनें और `Run workflow` दबाएँ।
3. Build सफल होने पर नीचे Artifacts में `UltimateCarRacing-debug-apk` डाउनलोड करें।
4. ZIP खोलकर `app-debug.apk` को Android फोन में install करें। पहली बार install करते समय browser/files app को अनुमति देनी पड़ सकती है।

## जरूरी बातें
- Package: `com.ultimate.carracing`
- Minimum Android: Android 6.0 (API 23); आपके Android 10 फोन पर चलना चाहिए।
- यह शुरुआती lightweight 3D-style arcade prototype है; यह console-quality 3D game नहीं है।
- APK इस ZIP में पहले से शामिल नहीं है; GitHub Actions इसे compile करेगा।
