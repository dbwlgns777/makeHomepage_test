# (주)테스트 홈페이지 모노레포

작은 기업형 홈페이지를 빠르게 운영하고 유지보수하기 쉬운 구성을 목표로 만든 예시 프로젝트입니다.

## 추천 조합
이번 범위는 메인 홈페이지 + 회사소개 + 제품소개 + 고객센터 + 관리자 페이지 중심의 소규모 사이트이므로,
프론트엔드는 **바닐라 HTML + CSS + ES Modules** 조합을 추천했습니다.

이유:
- 초기 구조가 단순해서 담당자가 바뀌어도 파악이 쉽습니다.
- 빌드 도구 의존 없이 정적 파일만으로 운영/수정이 가능합니다.
- 현재처럼 소개형 기업 홈페이지에는 과한 프레임워크보다 유지보수 비용이 낮습니다.

백엔드는 **Temurin OpenJDK 17 호환**을 기준으로 작성했고, **MySQL 8**에서 직접 CRUD하는 JDBC 구조로 구성했습니다.

## 구성
- `backend`: JDK 17 + Gradle + JDBC + MySQL 8 API 서버
- `frontend`: 사용자용 화면과 관리자용 화면을 분리한 정적 모듈 구조
  - `index.html`: 사용자 홈페이지
  - `admin.html`: 관리자 페이지
  - `js/public`: 사용자 화면 전용 스크립트
  - `js/admin`: 관리자 화면 전용 스크립트
  - `js/shared`: 공용 API/유틸리티
- `backend/sql/mysql-schema.sql`: MySQL 8 스키마/테이블 정의

## MySQL 8 연결 정보
- Host: `localhost`
- Port: `3306`
- Schema: `test_homepage`
- Username: `jihun`
- Password: `1234567`

## 스키마 / 테이블 / 컬럼명
### 1) `site_config`
사이트 기본 정보 1건을 저장합니다.
- `id`
- `company_name`
- `hero_title`
- `hero_subtitle`
- `hero_image_url`
- `created_at`
- `updated_at`

### 2) `nav_category`
상단 메뉴와 카테고리 설정을 저장합니다.
- `id`
- `slug`
- `label`
- `description`
- `sort_order`
- `visible`
- `created_at`
- `updated_at`

### 3) `page_content`
각 페이지 콘텐츠를 저장합니다.
- `page_key`
- `title`
- `subtitle`
- `body`
- `image_url`
- `highlight`
- `created_at`
- `updated_at`

### 4) `admin_account`
관리자 로그인 계정을 저장합니다.
- `id`
- `username`
- `password`
- `display_name`
- `created_at`
- `updated_at`

### 5) `admin_session`
로그인 후 발급된 관리자 세션 토큰을 저장합니다.
- `token`
- `username`
- `created_at`

## CRUD 반영 범위
- `site_config`: 조회(Read)
- `nav_category`: 생성(Create), 조회(Read), 수정(Update), 삭제(Delete)
- `page_content`: 조회(Read), 수정(Update)
- `admin_account`: 로그인 검증(Read)
- `admin_session`: 로그인 시 생성(Create), 인증 시 조회(Read)

## 실행 방법
### 1) MySQL 준비
1. MySQL 8을 `3306` 포트로 실행합니다.
2. 계정 `jihun` / 비밀번호 `1234567` 이 사용 가능해야 합니다.
3. 애플리케이션 시작 시 `test_homepage` 스키마와 기본 테이블/데이터를 자동 생성합니다.

### 2) 백엔드 실행
```bash
cd backend
gradle run
```

### 2-1) 백엔드 빌드
```bash
cd backend
gradle build
```

> 참고: MySQL JDBC 드라이버는 `build.gradle`의 Gradle 의존성으로 관리됩니다.

### 3) 프론트엔드 실행
정적 파일 서버만 있으면 됩니다. 예:
```bash
cd frontend
python3 -m http.server 4173
```

- 사용자 홈: `http://localhost:4173/`
- 관리자 화면: `http://localhost:4173/admin.html`
- API 서버: `http://localhost:8080`

## 기본 관리자 계정
- ID: `admin`
- PW: `test1234!`


## VS Code에서 Run 버튼이 안 보였던 이유
이 프로젝트는 처음에 Gradle/Maven 프로젝트 메타데이터가 없어서 VS Code가 Java 프로젝트와 메인 클래스를 자동 인식하지 못할 가능성이 있었습니다.

이번 수정에서 아래처럼 Gradle 기준으로 정리했습니다.
- `backend/build.gradle`: MySQL JDBC 의존성과 `application` 메인 클래스 설정 추가
- `backend/settings.gradle`: Gradle 프로젝트명 추가
- `.vscode/settings.json`: Gradle 프로젝트 자동 반영 설정 추가
- `.vscode/launch.json`: `com.testsite.homepage.AppServer` 실행 설정 추가

그래도 Run 버튼이 안 보이면 다음을 확인해 주세요.
1. VS Code에 **Extension Pack for Java**가 설치되어 있는지
2. 워크스페이스 루트를 `/workspace/makeHomepage_test` 전체로 열었는지
3. `Gradle for Java` / Java 확장이 Gradle 프로젝트를 정상 import 했는지
4. JDK가 VS Code에서 정상 인식되는지
