# ㄹㅈㄷ TV

Orange Pi Zero 3 / Android TV 12용 IPTV 스타일 앱 프로젝트입니다.

## 기능
- TV 리모컨 방향키로 채널 목록 탐색
- 방송사 공식 홈페이지 열기
- 사용 권한이 있는 HTTPS M3U/M3U8 재생목록 추가
- Media3 ExoPlayer 기반 스트림 재생

## 주의
기본 채널은 실제 방송 스트림이 아니라 각 방송사의 공식 웹사이트를 엽니다. 유료 IPTV의 내부 주소나 유료 방송을 추출·우회하지 않습니다. 본인이 이용 권한을 가진 재생목록만 추가하세요.

## 빌드
- Android Studio
- JDK 17
- Android SDK 35

Android Studio에서 이 저장소를 열고 Gradle Sync 후 app 모듈을 빌드하세요.
APK 출력 경로: `app/build/outputs/apk/debug/app-debug.apk`

## 패키지
`kr.legendtv.app`
