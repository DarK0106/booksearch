# 도서 검색 서비스

에이프리카 개발자 채용 사전 코딩 과제입니다. `books.csv`(30,000건)를 Oracle에 적재하고, 도서명으로 검색·정렬·페이징할 수 있는 웹 화면을 구현했습니다.

## 1. 실행 방법

### 사전 준비

Oracle XE 21c가 로컬에 실행 중이어야 합니다. 계정과 스키마를 아래처럼 준비합니다.

```sql
-- sqlplus / as sysdba
alter session set container = XEPDB1;

create user aifrica identified by aifrica1234;
grant connect, resource to aifrica;
alter user aifrica quota unlimited on users;
```

### 테이블 생성 및 데이터 적재

`scripts/` 아래 스크립트를 순서대로 실행합니다.

```bash
sqlplus aifrica/aifrica1234@localhost:1521/XEPDB1 @scripts/ddl.sql
sqlplus aifrica/aifrica1234@localhost:1521/XEPDB1 @scripts/data.sql
```

`data.sql`은 `books.csv`를 Oracle `INSERT ALL` 구문(250건 단위 배치)으로 변환한 파일입니다. 한글이 포함되어 있으므로 실행 전 `NLS_LANG=.AL32UTF8` 설정을 권장합니다.

### 애플리케이션 실행

```bash
./gradlew bootRun
```

브라우저에서 `http://localhost:8080/` 으로 접속합니다.

> 접속 정보는 `src/main/resources/application.yml`에 있습니다. 로컬 개발용 계정이라 그대로 커밋했습니다.

## 2. 사용한 기술

- Java 21, Spring Boot 3.5.x, Gradle
- Spring Data JPA, Thymeleaf
- Oracle Database 21c XE

## 3. 구현한 범위

- **도서명 검색** — `findByTitleContaining`으로 부분 일치 검색
- **검색 결과 목록** — 도서명/저자/출판사/카테고리/출간일/ISBN/가격/재고 표시
- **페이지 이동** — 페이지당 10건, 이전/다음 및 현재 페이지 표시
- **검색 결과가 없는 경우** — "검색 결과가 없습니다" 안내 문구 출력
- **정렬** — 기본순(id) / 가나다순 / 가격 낮은순 / 가격 높은순
- **잘못된 파라미터 처리** — `?page=abc`, `?page=-1` 등이 들어와도 400 대신 1페이지로 보정. 정렬 파라미터도 허용된 값만 `Sort`로 매핑해서 존재하지 않는 컬럼명이 넘어와도 예외가 발생하지 않도록 처리

### 구조

```
com.test.java.books
├── controller  BookController   요청 파라미터 검증, 모델 바인딩
├── service     BookService      페이지 보정, 정렬 조건 매핑
├── repository  BookRepository   Spring Data JPA
└── entity      Book
```

## 4. 구현하지 못했거나 의도적으로 생략한 부분

- **CSV 적재를 애플리케이션 코드가 아닌 SQL 스크립트로 처리했습니다.** 제한 시간 안에서는 적재 로직보다 검색·페이징 쪽에 시간을 쓰는 것이 낫다고 판단했습니다.
- **DTO를 두지 않고 엔티티를 그대로 뷰에 넘겼습니다.** 조회 전용 화면이고 노출하면 안 되는 필드가 없어서 계층을 하나 줄였습니다.
- **저자·출판사·카테고리 검색과 가격/출간일 범위 조건은 구현하지 않았습니다.** 요구사항이 도서명 검색이라 범위를 좁혔습니다.
- **페이지 바가 이전/다음 형태입니다.** 1~10 같은 번호 목록은 넣지 않았습니다.
- **테스트 코드를 작성하지 못했습니다.**

## 5. 시간이 더 있었다면 개선하고 싶은 부분

- **검색 조건이 늘어날 때를 대비한 QueryDSL 도입.** 지금은 조건이 도서명 하나뿐이라 파생 쿼리로 충분하지만, 저자·출판사·가격 범위 같은 조건이 추가되면 동적 쿼리가 필요합니다.
- **`title LIKE '%키워드%'`의 한계.** 앞에 와일드카드가 붙으면 인덱스를 타지 못합니다. 지금은 30,000건이라 문제가 없지만 데이터가 커지면 Oracle Text 인덱스나 별도 검색 엔진을 고려해야 합니다.
- **`published_date`를 `VARCHAR2`로 두었습니다.** `YYYY-MM-DD` 포맷이라 문자열 정렬이 날짜 정렬과 일치해서 그대로 두었지만, 기간 검색이 필요해지면 `DATE` 타입으로 바꾸는 것이 맞습니다.
- **깊은 페이지의 성능.** `OFFSET`이 커질수록 느려지므로 커서 기반 페이징을 검토하고 싶습니다.
- **DB 접속 정보 외부화**와 테스트 코드 추가.
