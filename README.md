# Noor Photo Studio

Android offline photo editor starter project.

## Included
- Arabic RTL Android interface
- Offline color presets: Naqi, Quality, Sunrise, Bookstore, Hawaii, Bright, Night and Portrait
- Local tone/brightness/contrast adjustments
- Gentle pixel smoothing approximation
- Save edited image to `Pictures/NoorStudio`
- GitHub Actions workflow that builds a debug APK

## Build on GitHub
1. Create a GitHub repository named `noor-photo-studio`.
2. Push this project to its `main` branch.
3. Open **Actions** and select **Build Noor Photo Studio APK**.
4. Download the `NoorPhotoStudio-debug-apk` artifact after the workflow succeeds.

## Honest capability note
This version uses conventional on-device image processing. The "skin" operation is a gentle smoothing approximation, not AI face detection or blemish-aware inpainting. True offline AI retouching, portrait segmentation, super-resolution and night denoising need compatible bundled ML models and device-performance testing. No network permission is declared by the app.
