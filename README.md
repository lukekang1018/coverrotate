# 커버 회전 (Cover Rotate)

갤럭시 Z 플립 외부 화면의 방향을 바꿔 주는 작은 안드로이드 앱입니다.
외부 화면(display 1)에 1x1 크기의 보이지 않는 창을 띄워 화면 방향을 요청합니다.

## 기능
- 자동 회전(네 방향)
- 5초 뒤 현재 방향 고정
- 알림을 눌러 끄기

## 요구 사항
- 외부 화면에서 앱을 쓸 수 있는 갤럭시 Z 플립 (플립5 이후)
- Android 11(API 30) 이상
- One UI 8.5 기기에서 자동 회전 동작 확인

## 사용법
1. APK를 설치합니다.
2. 앱에서 "다른 앱 위에 표시"를 허용합니다.
3. 원하는 방향을 선택하고 휴대폰을 접습니다.

재부팅 후에는 방향을 다시 선택해야 합니다.

## 빌드 (Ubuntu 24.04)
```
sudo apt-get install aapt apksigner zipalign dalvik-exchange android-sdk-platform-23 openjdk-21-jdk-headless
bash build.sh
```
처음 빌드하면 서명 키 `key.jks`가 만들어집니다. 이 파일은 커밋하지 마세요.
