# THERMO SAFETY · Android v1.0.1
SOVEREIGN / FIELD & LIFE · Developed by 심재훈

## v1.0.1 변경 사항
- 결과 카드 및 단계별 기준표: 자체 벡터 원형 i, 원형 느낌표, 삼각형 느낌표, 팔각형 느낌표. 기존 계산/색상/인트로 유지.
- 기존 저장소의 프로젝트 하위 폴더에서 MainActivity.java와 app/build.gradle만 교체 가능. 기존 워크플로 사용 시 APK 파일명은 1.0.0으로 남을 수 있지만 내부 앱 버전은 1.0.1.

## 구성
- iOS v1.0.3의 원본 이미지, 색상, 레이아웃, 계산식과 참고 단계/안전 문구를 기반으로 재구현.
- Java + Android SDK 네이티브 View. WebView/서버/광고/분석 SDK/인터넷 권한 없음.
- Android 8.0(API 26) 이상, compile/target SDK 35. AGP 8.9.2 + Gradle 8.11.1 + JDK 17.
- 인트로 1.25초 + 페이드, 회전 링, 로고 확대. 시스템 애니메이션 비활성화 시 생략. 탭해서 생략 가능.
- 기온 20℃ 이상, 습도 5~100%; 기온 50℃ 초과 또는 습도 99% 초과 시 외삽값만 표시. 복사열/작업강도/보호구 미반영. WBGT 및 작업 허가 판단 대체 금지.

## 1. GitHub에서 첫 APK 빌드
1. 새 저장소 `thermo-safety-android` 생성(소스 공개 여부는 본인 선택).
2. 압축 내부 항목 `app`, `tests`, `build.gradle`, `settings.gradle`, `gradle.properties`, `README.md` 업로드. `.gitignore`도 가능하면 업로드. 최상위에 한 프로젝트만 두세요.
3. 저장소 최상위에서 Add file → Create new file → `.github/workflows/build.yml` 생성. 패키지의 동일 파일 내용 전체를 붙여 넣고 커밋. ZIP 속 숨김 경로를 그대로 업로드했다면 이 단계 생략.
4. Actions → Build THERMO SAFETY Android APK → Run workflow. `release_signed` 체크하지 않음.
5. 성공 내역의 Artifacts → `THERMO-SAFETY-Android-APK` ZIP 다운로드/압축 해제 → `THERMO_SAFETY-1.0.1-preview.apk` 확보. SHA256SUMS.txt 포함.
6. 안드로이드 테스트 기기에서 APK 열기. 설치 출처에 대한 시스템 허가가 필요할 수 있음. 기기 보안 정책에 따라 제한 가능. 설치 후 해당 출처의 설치 허가는 다시 끌 수 있음.

첫 빌드는 시험용 debug 서명입니다. GitHub의 임시 실행 환경이 새 debug 키를 만들 수 있으므로 이후 동일 패키지 업데이트가 실패할 수 있습니다. 이 경우 시험판 제거 후 설치(데이터 삭제 가능). 시험판 ID `com.sovereign.thermosafety.preview`는 정식판 ID와 분리되어 있습니다. 정식 공유에는 아래의 본인 키를 사용하세요.

## 2. 지속 배포를 위한 본인 릴리스 서명
JDK가 설치된 본인 PC에서 아래 명령을 실행합니다. 키 파일은 저장소 밖 안전한 곳에 보관하고 비밀번호도 별도 보관하세요. 서명 키를 잃으면 동일 앱 업데이트가 어려워집니다.

```powershell
keytool -genkeypair -v -keystore thermo-release.p12 -storetype PKCS12 -alias thermo -keyalg RSA -keysize 2048 -validity 10000
[Convert]::ToBase64String([IO.File]::ReadAllBytes((Resolve-Path .\thermo-release.p12).Path)) | Set-Clipboard
```

GitHub 저장소 → Settings → Secrets and variables → Actions → New repository secret, 다음 네 항목을 본인만 입력합니다.
- `ANDROID_KEYSTORE_BASE64`: 위 명령으로 클립보드에 복사한 값
- `ANDROID_STORE_PASSWORD`: 키 저장소 비밀번호
- `ANDROID_KEY_ALIAS`: `thermo`
- `ANDROID_KEY_PASSWORD`: PKCS12에서 저장소와 동일한 비밀번호 사용

클립보드를 비운 뒤 Actions → Run workflow → `release_signed` 체크. 결과물은 `THERMO_SAFETY-1.0.1.apk`, 패키지 ID `com.sovereign.thermosafety`. 키/비밀번호/base64를 채팅이나 공개 저장소에 올리지 마세요. 빌드에서 APK 서명 검증과 SHA-256 생성. 향후 업데이트는 같은 키, 같은 앱 ID, 증가한 versionCode로 빌드합니다.

실기기 검증 후 GitHub Releases에서 태그 `v1.0.1` 및 Release 생성 → 정식 서명 APK와 SHA256SUMS.txt 직접 첨부. 공개 저장소 Release 링크로 공유 가능. 비공개 저장소 Release는 접근 권한이 필요합니다. 사내 공식 배포는 관련 승인 별도. OS/스토어 정책 및 개발자 인증 요건 확인 필요.

## 3. 검증 범위 및 첫 실기기 체크
- Java 계산 코어 컴파일/실행, 경계값/입력 오류, Python 기준 28,896 조합의 반올림 및 단계 비교 통과.
- 원본 iOS 아이콘 2개와 Android 리소스 바이트 일치.
- Android SDK 및 Gradle 다운로드 접근 제한으로 현재 환경에서 APK 전체 빌드/설치/렌더링은 미검증. GitHub Actions 성공 이후에만 APK 생성 확인 가능.
- 체크: 인트로, 기온/습도 입력 및 키보드 닫기, 결과 단계 색상/텍스트, 입력 변경 후 이전 결과 삭제, 50℃/99% 경계, 비행기 모드, 작은 화면·큰 글꼴·가로 회전. 실제 안전 작업 기준으로 사용하지 마세요.

## 4. Windows에서 로컬 빌드(선택)
Android Studio로 이 폴더를 열고 JDK 17 및 Android SDK 35, Gradle 8.11.1을 설정한 다음 Gradle sync. `gradle :app:assembleDebug` 또는 Android Studio Build APK(s). 패키지에는 Gradle wrapper 실행 파일이 포함되지 않아 로컬 Gradle 설치가 필요할 수 있습니다. GitHub Actions는 Gradle을 자동 설치합니다.

참고: https://developer.android.com/build/releases/agp-8-9-0-release-notes
개발자 인증: https://developer.android.com/developer-verification
