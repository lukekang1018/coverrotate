# CoverRotate (커버 회전)

삼성 갤럭시 플립 시리즈에서 사용하는 앱으로, 휴대폰을 접은 상태에서 커버 디스플레이를 사용할 때 화면을 회전할 수 있게 해 주는 프로그램입니다.

갤럭시 Z 플립 외부 화면(display 1)에 1x1 크기의 보이지 않는 창을 띄워 화면 방향을 요청합니다.

## 기능
- 자동 회전(네 방향)
- 5초 뒤 현재 방향 고정
- 알림을 눌러 끄기

## 요구 사항
- 외부 화면에서 앱을 쓸 수 있는 갤럭시 Z 플립 (플립5 이후)
- Android 11(API 30) 이상
- One UI 8.5 기기에서 자동 회전 동작 확인
- 설치용 Windows PC (Android SDK Platform-Tools / ADB 사용)

## 다운로드

**[⬇ CoverRotate-v1.5.apk 내려받기](https://github.com/lukekang1018/coverrotate/releases/download/v1.5/CoverRotate-v1.5.apk)**

- 파일 이름: `CoverRotate-v1.5.apk`
- 전체 릴리스 보기: https://github.com/lukekang1018/coverrotate/releases

## 실행 화면

<img src="docs/screenshot-main.jpg" alt="커버 회전 실행 화면" width="320">

## 실행 영상

[![CoverRotate 실행 영상](docs/video-thumb.jpg)](https://github.com/lukekang1018/coverrotate/releases/download/v1.5/CoverRotate-v1.5-demo.mp4)

▶ [실행 영상 보기 (mp4, 약 34초)](https://github.com/lukekang1018/coverrotate/releases/download/v1.5/CoverRotate-v1.5-demo.mp4)

![커버 화면 회전 미리보기 (GIF)](docs/demo.gif)

## 설치 방법 (Windows PC + ADB)

이 앱은 스마트폰에 파일을 복사하는 방식이 아니라, **Windows PC에서 ADB 명령으로 설치**합니다. 아래 순서를 차례로 따라 하세요.

### 준비물
- Windows PC
- USB 케이블 (데이터 전송이 되는 케이블)
- 갤럭시 Z 플립 휴대폰

### 1. PC에 Android SDK Platform-Tools 받기
1. [Android SDK Platform-Tools 공식 내려받기](https://developer.android.com/tools/releases/platform-tools) 페이지에서 **Windows용 Platform-Tools**를 내려받습니다.
2. 내려받은 압축 파일을 풉니다.
3. 압축을 푼 `platform-tools` 폴더를 `C:\` 바로 아래에 둡니다. → `C:\platform-tools`

   > 폴더 경로에 한글이나 공백이 없도록 `C:` 드라이브 맨 위에 두는 것이 가장 간단합니다.

### 2. 휴대폰에서 개발자 옵션 켜기
1. **설정 → 휴대전화 정보 → 소프트웨어 정보**로 들어갑니다.
2. **빌드번호**를 연속으로 7번 누릅니다. ("개발자 모드가 켜졌습니다" 같은 안내가 나오면 됩니다.)
3. **설정 → 개발자 옵션**으로 들어가 **USB 디버깅**을 켭니다.
   - USB 디버깅이 회색으로 보여 켤 수 없다면, **보안 위험 자동 차단**을 잠시 끈 뒤 다시 시도하세요. 설치가 끝나면 다시 켜면 됩니다.

### 3. USB로 연결하고 디버깅 허용
1. 휴대폰을 USB 케이블로 PC에 연결합니다.
2. 휴대폰 화면에 뜨는 **"USB 디버깅을 허용하시겠습니까?"** 창에서 **허용**을 누릅니다. (창이 다시 뜨지 않게 하려면 "항상 허용"을 선택해도 됩니다.)

### 4. APK를 넣고 PowerShell에서 설치
1. 위 [다운로드](#다운로드)에서 받은 `CoverRotate-v1.5.apk` 파일을 `C:\platform-tools` 폴더 안에 넣습니다.
2. 윈도우에서 **Windows PowerShell**을 엽니다. (시작 버튼 → "PowerShell" 검색 → **Windows PowerShell**)
3. 아래 세 명령을 **한 줄씩 차례로** 입력합니다.

```
cd C:\platform-tools
.\adb shell settings put global verifier_verify_adb_installs 0
.\adb install -r CoverRotate-v1.5.apk
.\adb shell settings put global verifier_verify_adb_installs 1
```

| 명령 | 하는 일 |
| --- | --- |
| `cd C:\platform-tools` | platform-tools 폴더로 이동 |
| `.\adb shell settings put global verifier_verify_adb_installs 0` | 설치하는 동안 ADB 설치 검사를 잠시 끔 |
| `.\adb install -r CoverRotate-v1.5.apk` | APK 설치 (이미 설치되어 있으면 덮어쓰기) |
| `.\adb shell settings put global verifier_verify_adb_installs 1` | 꺼 두었던 설치 검사를 원래대로 다시 켬 |

> **꼭 기억하세요**
> - 마지막 명령 끝의 `1`을 빠뜨리지 마세요. `0`은 설치를 막는 검사를 잠시 멈추는 값이고, `1`은 그것을 원래대로 되돌리는 값입니다.
> - 설치가 끝나면 휴대폰의 **개발자 옵션 → USB 디버깅**과, 꺼 두었다면 **보안 위험 자동 차단**도 다시 켜 두세요.

### 5. 설치 확인
스마트폰 화면에 **coverrotate** 앱이 생겼으면 설치 성공입니다.

## 사용 방법 (앱 실행 방법 안내)

APK를 설치한 뒤 앱을 엽니다. 앱 화면에 있는 버튼은 다음 순서로 사용합니다.

1. **① 다른 앱 위에 표시 허용** : 갤럭시 스마트폰앱에서 설정
   - 허용하면 상태 줄이 **"권한 허용됨. 방향을 선택하세요."** 로 바뀝니다.
2. **② 자동 회전 (네 방향)** : 실행하면 원하는 방향으로 회전
3. **③ 5초 뒤 지금 방향 고정** : 원하는 방향 고정하기 위한 설정, 버튼 누르고 5초 뒤 화면이 고정되니 앱 밖으로 나가서 회전하고 진동이 울리면 화면 고정됨
4. **끄기** : 실행 종료 (알림을 눌러서도 끌 수 있습니다)
5. 재부팅 시에는 프로그램 다시 실행해야 함

| 화면의 버튼 | 기능 |
| --- | --- |
| ① 다른 앱 위에 표시 허용 | 갤럭시 스마트폰앱에서 설정 (다른 앱 위에 표시 권한 허용) |
| ② 자동 회전 (네 방향) | 실행하면 원하는 방향으로 회전 |
| ③ 5초 뒤 지금 방향 고정 | 원하는 방향 고정하기 위한 설정 — 버튼 누르고 5초 뒤 화면이 고정되니 앱 밖으로 나가서 회전하고 진동이 울리면 화면 고정됨 |
| 끄기 | 실행 종료 |

재부팅 후에는 방향을 다시 선택해야 합니다.

## 빌드 (Ubuntu 24.04)
```
sudo apt-get install aapt apksigner zipalign dalvik-exchange android-sdk-platform-23 openjdk-21-jdk-headless
bash build.sh
```
처음 빌드하면 서명 키 `key.jks`가 만들어집니다. 이 파일은 커밋하지 마세요.
