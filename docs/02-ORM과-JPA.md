# ORM과 JPA

## ORM

**ORM**(Object-Relational Mapping)은 객체와 DB 테이블을 연결(매핑)해서,
SQL과 변환 코드를 개발자 대신 만들어주는 기술이다.

DB는 데이터를 **테이블(행과 열)** 로 저장하고, 자바는 **객체** 로 다룬다.<br>
그래서 둘 사이를 오갈 때마다 누군가 바꿔줘야 하는데,
지금까지는 개발자가 SQL과 변환 코드로 직접 바꿨다면 ORM은 이걸 대신 해준다.

| 자바 | DB |
| --- | --- |
| 클래스 | 테이블 |
| 객체 하나 | 행(row) 하나 |
| 필드 | 컬럼 |
| 다른 객체 참조 | 외래 키(FK) |

## JPA, Hibernate, Spring Data JPA

이름이 비슷하지만 역할이 다르다.

| 이름 | 역할 |
| --- | --- |
| **JPA** | 자바에서 ORM을 어떻게 쓸지 정해둔 **규칙(인터페이스)**. 현재 이름은 Jakarta Persistence |
| **Hibernate** | JPA 규칙을 실제로 **구현한 라이브러리**. 가장 많이 쓰인다 |
| **Spring Data JPA** | JPA를 더 쉽게 쓰도록 스프링이 제공하는 도구. `JpaRepository` 등을 제공한다 |

JDBC가 인터페이스이고 드라이버가 구현체였던 것처럼, JPA는 인터페이스이고 Hibernate가 구현체다.

## 코드 비교

같은 회원 조회를 JdbcTemplate과 JPA로 비교하면 다음과 같다.

```java
// JdbcTemplate: SQL과 변환을 직접 작성
Member m = jdbcTemplate.queryForObject(
        "SELECT id, name FROM member WHERE id = ?",
        (rs, rowNum) -> new Member(rs.getLong("id"), rs.getString("name")),
        1L);

// JPA (Spring Data JPA): SQL도 변환도 작성하지 않는다
Member m = memberRepository.findById(1L).orElseThrow();
```

JPA는 클래스에 붙은 매핑 정보를 보고 SQL을 만들고, 결과를 객체로 바꿔서 돌려준다.

## 정리

| | JdbcTemplate | JPA |
| --- | --- | --- |
| 필드 추가 시 | 관련 SQL과 변환 코드 전부 수정 | 클래스에 필드 하나만 추가 |
| SQL 작성 | 개발자가 직접 | JPA가 자동 생성 |
| 결과 변환 | 개발자가 직접 | JPA가 자동 처리 |

> 개발자는 SQL 대신 **자바 객체만 다루면** 되고, 객체와 테이블 사이의 변환은 JPA가 맡는다.

---

[← 이전: JPA 이전](01-JPA-이전.md) | [다음: 엔티티 →](03-엔티티.md)
