# ABCD

Screenshot nahi — sirf Android Accessibility Tree se screen padhta hai, aur green/red
boxes se overlay dikhata hai (green = text/label mila, red = element mila par khaali).

## Setup steps (phone se hi, GitHub ke through)

1. GitHub par naya repository banao (naam: ABCD), **public** rakho (free Actions ke liye easy hai).
2. Is poore folder ka content us repo mein daalo (Termux se git push, ya GitHub mobile
   app/website se file-by-file upload).
3. Repo mein push hote hi `.github/workflows/build-apk.yml` khud chal jaayega.
4. GitHub repo ke "Actions" tab mein ja kar build complete hone ka wait karo (2-5 min).
5. Build complete hone ke baad, usi Actions run ke "Artifacts" section se
   `abcd-debug-apk` download karo (ek zip milega, usme APK hai).
6. Phone mein APK install karo ("unknown apps" permission maangega, allow karo).
7. App kholo:
   - Button 1 se Accessibility Settings mein jao, "ABCD" dhoond ke ON karo.
   - Button 2 se "Draw over other apps" permission do.
8. Notification bar neeche khींcho, Quick Settings edit karo, "ABCD Overlay" tile ko
   drag karke add karo.
9. Ab kisi bhi app ko khol ke us tile ko tap karo — green/red boxes dikhne chahiye.

## Termux se push karne ka tarika

```bash
cd ABCD
git init
git remote add origin https://github.com/TUMHARA-USERNAME/ABCD.git
git add .
git commit -m "first version"
git branch -M main
git push -u origin main
```

(GitHub login ke liye Personal Access Token banana padega — password se push nahi hota.)
