# Farmer's Delight Paper Edition — 0.4.0-alpha

Minecraft Java 26.4.1 / Paper / Java 25 대상의 독립형 플러그인 소스 프로젝트입니다.

## 이번 수정: 플러그인이 적용된 것을 확인할 수 있는 메뉴 추가

- `/fd` 또는 `/fd menu`: Farmer's Delight 아이템 도감 GUI 열기
- 도감에서 아이템을 클릭하면 해당 커스텀 아이템을 인벤토리에 지급
- 아이템이 45개를 넘으면 이전/다음 페이지로 이동
- `/fd recipes`: 등록된 레시피 목록
- `/fd give <all|아이템ID> [수량]`: 관리자 전용 아이템 지급
- `/fd help`: 명령어 안내

이 메뉴는 바닐라 크리에이티브 인벤토리의 실제 신규 탭이 아니라, Paper 플러그인만으로 구현한 인게임 전용 도감 GUI입니다. 순수 Paper 플러그인은 클라이언트의 아이템 레지스트리와 크리에이티브 탭을 새로 등록할 수 없습니다. 따라서 모드처럼 E 인벤토리 안에 실제 탭을 추가하는 것은 서버 플러그인만으로 구현할 수 없습니다.

## Windows에서 JAR 만들기

1. Windows 컴퓨터에 **JDK 25 이상**을 설치합니다. (Paper 26.1 이상은 Java 25 이상이 필요합니다.)
2. Gradle 9.x를 설치하고 PATH에 등록합니다.
3. 이 프로젝트 폴더를 압축 해제한 뒤 `BUILD-WINDOWS.bat`을 더블클릭합니다.
4. 빌드가 성공하면 프로젝트 폴더에 `FarmersDelightPaper-0.4.0-alpha.jar`가 복사됩니다.
5. 이 `.jar`가 서버에 넣는 파일입니다. ZIP이나 압축 해제한 폴더를 플러그인처럼 넣으면 안 됩니다.

설치 확인 명령:

```bat
java -version
gradle --version
gradle clean build
```

필요한 설치 안내:
- JDK 25: https://adoptium.net/installation/
- Gradle: https://gradle.org/install/
- Paper 플러그인 개발 안내: https://docs.papermc.io/paper/dev/project-setup/

빌드 결과는 `build\libs\FarmersDelightPaper-0.4.0-alpha.jar`에도 생성됩니다.

## 실행 확인

빌드가 성공해도 Aternos에서 바로 사용할 수 있다는 뜻은 아닙니다. Aternos는 일반적으로 임의의 JAR 업로드를 지원하지 않으므로, 해당 플러그인이 Aternos 플러그인 목록에 등록되어 있어야 합니다. 별도 Paper 테스트 서버에서는 `plugins` 폴더에 JAR을 넣고 서버를 재시작한 다음 `/plugins`에서 초록색 활성화 여부와 `/fd` 명령어를 확인합니다.

## Aternos 주의

Aternos는 일반적으로 임의로 만든 JAR 파일을 직접 업로드하는 것을 허용하지 않습니다. Aternos 플러그인 목록에서 설치한 기존 플러그인과 이 프로젝트에서 빌드한 커스텀 JAR은 서로 다른 파일입니다. 이 소스 ZIP 자체를 `plugins` 폴더에 넣어도 플러그인으로 실행되지 않습니다. Aternos에서 이 프로젝트를 사용하려면 Aternos의 공식 플러그인 목록에 해당 플러그인이 등록되어 있어야 합니다.

## 기능 범위와 한계

이 버전은 기존 알파의 기본 작물, 요리 냄비/도마 GUI, 일부 레시피와 음식을 포함하며, 새 아이템 도감 메뉴를 추가했습니다. 원본 Farmer's Delight의 완전한 복제품은 아닙니다. 원본의 모든 아이템/레시피, 전용 블록 모델, 작물의 고유 성장 형태, 전체 리소스팩, 조리 애니메이션, 원본 밸런스는 아직 완성·검증되지 않았습니다.

아이템은 현재 바닐라 재료 아이템을 기반으로 이름/설명을 붙여 구분합니다. 전용 외형 리소스팩은 아직 포함되어 있지 않습니다.

## 빌드

필요: JDK 25, Gradle 9.x, 인터넷 연결, Paper 26.4.1 API 저장소 접근.

```bash
gradle build
```

결과 파일:

```text
build/libs/FarmersDelightPaper-0.4.0-alpha.jar
```

현재 작업 컨테이너에는 JDK 21만 있고 Gradle이 설치되어 있지 않으며 외부 다운로드도 제한되어 있어 실행 JAR을 빌드하지 못했습니다. 따라서 제공 파일은 빌드 보조 스크립트를 포함한 소스 ZIP이며 검증된 JAR이 아닙니다.


## 온라인 JAR 빌드 (GitHub Actions)

1. 이 폴더의 내용을 GitHub 저장소에 업로드합니다.
2. 저장소의 **Actions** 탭에서 **Build Farmer's Delight Paper plugin**을 선택합니다.
3. **Run workflow**를 누릅니다.
4. 빌드가 성공하면 실행 결과 아래 **Artifacts**에서 `FarmersDelightPaper-0.4.0-alpha`를 다운로드합니다.
5. 내려받은 ZIP 안의 `.jar` 파일을 확인합니다.

이 작업은 GitHub-hosted runner에서 Java 25와 Gradle 9.2.1로 빌드합니다. GitHub Actions 사용 및 Artifact 다운로드에는 GitHub 계정이 필요합니다.
