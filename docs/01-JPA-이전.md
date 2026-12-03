# JPA 이전

## JDBC
**JDBC**(Java Database Connectivity)는 자바에서 DB에 접속해 SQL을 보내고 결과를 받는 표준 API이다.<br>
개발자 입장에서는 PostgreSQL이든 MySQL이든 신경 쓸 필요 없이
JDBC 하나만 익히면 어떤 DB든 같은 코드로 다룰 수 있다.

![JDBC 구조](images/jdbc-layers.svg)

이게 가능한 이유는 위 구조처럼 역할이 층으로 나뉘어 있기 때문이다.

- **우리 코드**: JDBC API만 호출한다. 어떤 DB를 쓰는지 모른다.
- **JDBC API**: 연결, SQL 실행, 결과 읽기에 대한 규칙(인터페이스)만 정해둔다. DB 종류와 관계없이 똑같다.
- **DriverManager / DataSource**: 접속 주소(`jdbc:postgresql:...`, `jdbc:h2:...`)를 보고 맞는 드라이버를 골라준다.
- **드라이버 (JDBC Drivers)**: 각 DB 회사가 만든 JDBC 구현체로, 해당 DB와 실제로 통신한다.

DB를 바꾸면 아래쪽 드라이버와 DB만 바뀌고, 위쪽 우리 코드는 그대로다.

### JDBC 사용 순서

JDBC로 DB를 사용할 때는 다음 다섯 단계를 거친다.

1. **연결**: `Connection`으로 DB와 연결한다.
2. **SQL 준비**: 실행할 SQL을 `PreparedStatement`에 담는다.
3. **실행**: SQL을 실행하고 결과를 `ResultSet`으로 받는다.
4. **변환**: `ResultSet`에서 컬럼 값을 하나씩 꺼내 자바 객체에 넣는다.
5. **닫기**: 사용한 `ResultSet`, `PreparedStatement`, `Connection`을 닫는다.

```java
Connection conn = dataSource.getConnection();                  // 1. 연결
PreparedStatement ps = conn.prepareStatement(
        "SELECT id, name FROM member WHERE id = ?");           // 2. SQL 준비
ps.setLong(1, 1L);
ResultSet rs = ps.executeQuery();                              // 3. 실행
rs.next();
Member m = new Member(rs.getLong("id"), rs.getString("name")); // 4. 변환
rs.close(); ps.close(); conn.close();                          // 5. 닫기
```

### JDBC의 문제점

조회 하나에도 이만큼의 코드가 필요하고, 저장·수정·삭제마다 같은 과정을 반복해야 한다.<br>
특히 연결, 실행, 닫기는 어떤 SQL이든 항상 같은 코드라서 **반복 코드가 많다.**

## JdbcTemplate

JDBC의 반복 코드를 줄이기 위해 스프링이 제공하는 도구다.<br>
연결, 실행, 닫기처럼 매번 똑같은 부분은 스프링이 대신 처리하고, 개발자는 **SQL과 결과 변환**만 작성한다.

| 단계 | JDBC | JdbcTemplate |
| --- | --- | --- |
| 1. 연결 | 개발자 | 스프링 |
| 2. SQL 준비 | 개발자 | **개발자** |
| 3. 실행 | 개발자 | 스프링 |
| 4. 변환 | 개발자 | **개발자** |
| 5. 닫기 | 개발자 | 스프링 |

```java
Member m = jdbcTemplate.queryForObject(
        "SELECT id, name FROM member WHERE id = ?",                         // SQL
        (rs, rowNum) -> new Member(rs.getLong("id"), rs.getString("name")), // 변환
        1L);
```

JDBC에서 일곱 줄이던 코드가 한 문장으로 줄었다.

### JdbcTemplate의 한계

반복 코드는 줄었지만 **SQL 작성과 결과 변환은 여전히 개발자 몫**이다.<br>
예를 들어 `Member`에 `age` 필드를 하나 추가하면

- INSERT, SELECT, UPDATE 등 관련된 SQL을 전부 찾아서 고쳐야 한다.
- 결과를 객체로 옮기는 변환 코드도 전부 고쳐야 한다.
- SQL은 문자열이라 오타가 있어도 실행하기 전까지 알 수 없다.

## 정리: SQL을 직접 다룰 때의 문제

위 문제는 JdbcTemplate만의 문제가 아니라, **SQL을 개발자가 직접 작성하는 방식이라면 모두 똑같이 발생한다.**<br>
JdbcTemplate은 반복 코드만 해결했을 뿐, SQL과 객체 사이를 손으로 번역해야 하는 문제는 그대로 남아 있다.

| 문제 | JDBC | JdbcTemplate | JPA |
| --- | --- | --- | --- |
| 연결/실행/닫기 반복 코드 | 있음 | **해결** | 해결 |
| SQL 직접 작성, 객체와 수동 변환 | 있음 | 있음 | **해결** |

> **주요 문제점**
> - 필드 하나만 바뀌어도 관련 SQL과 변환 코드를 전부 찾아서 고쳐야 한다.
> - SQL은 문자열이라 오타가 있어도 실행하기 전까지 알 수 없다.
> - 개발자가 객체(자바)와 테이블(DB) 사이를 계속 손으로 번역해야 한다.

이 번역을 대신해주는 것이 **ORM**이고, 자바의 ORM 표준이 **JPA**다.

---

[다음: ORM과 JPA →](02-ORM과-JPA.md)
