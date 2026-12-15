# About JPA

JPA를 학습한 내용을 정리한 저장소입니다.

## 학습 노트

| 번호 | 주제 | 내용 |
| --- | --- | --- |
| 01 | [JPA 이전](docs/01-JPA-이전.md) | JDBC, JdbcTemplate, SQL을 직접 다룰 때의 문제 |
| 02 | [ORM과 JPA](docs/02-ORM과-JPA.md) | ORM, JPA·Hibernate·Spring Data JPA의 관계 |
| 03 | [엔티티](docs/03-엔티티.md) | `@Entity`, `@Id`, `@Column` 등 엔티티 매핑 |
| 04 | [기본 키 생성](docs/04-기본-키-생성.md) | 자연 키와 대리 키, `@GeneratedValue` 전략(IDENTITY, SEQUENCE, TABLE, AUTO), 시퀀스와 `allocationSize` |
| 05 | [Repository](docs/05-Repository.md) | `JpaRepository`, 상속받은 메서드와 나가는 SQL, 쿼리 메서드 맛보기 |
| 06 | [영속성 컨텍스트](docs/06-영속성-컨텍스트.md) | 엔티티의 상태, 1차 캐시, 변경 감지, 쓰기 지연, 플러시 |
| 07 | [트랜잭션](docs/07-트랜잭션.md) | 커밋과 롤백, `@Transactional`, Service 계층, `readOnly`, 롤백되는 예외 |

## 실습 코드

- [`entity/Member.java`](src/main/java/io/github/ysh011130/aboutjpa/entity/Member.java): 회원 엔티티
- [`repository/MemberRepository.java`](src/main/java/io/github/ysh011130/aboutjpa/repository/MemberRepository.java): 회원 Repository

## 기술 스택

| 영역 | 기술 |
| --- | --- |
| Language | Java 21 |
| Framework | Spring Boot 4.2, Spring Data JPA (Hibernate) |
| Database | H2 (in-memory) |
| Etc | Lombok, Maven |
