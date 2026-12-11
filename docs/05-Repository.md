# Repository

## Repository가 필요한 이유

03, 04에서 만든 Member 엔티티는 **테이블이 어떻게 생겼는지**만 정한 것이다.<br>
실제로 회원을 DB에 저장하거나 꺼내려면, 그 일을 맡을 곳이 따로 필요하다.

01에서 JDBC로 회원을 저장하려면 이런 코드를 직접 써야 했다.

```java
String sql = "insert into member (discord_id, discord_name) values (?, ?)";
PreparedStatement ps = connection.prepareStatement(sql);
ps.setString(1, member.getDiscordId());
ps.setString(2, member.getDiscordName());
ps.executeUpdate();
```

저장, 조회, 삭제마다 이런 코드가 필요하고, 엔티티가 늘어나면 그만큼 똑같은 코드가 반복된다.

**Repository**는 **DB에 저장하고 꺼내는 일만 모아둔 곳**이다.<br>
다른 코드는 SQL을 몰라도 `memberRepository.save(member)`처럼 부르기만 하면 된다.

## Repository 만들기: JpaRepository

Spring Data JPA에서는 **`JpaRepository`를 상속한 인터페이스**만 만들면 된다.

### 이름 짓기

Repository는 **엔티티 하나에 하나씩** 만들고, 이름은 **`엔티티 이름 + Repository`**로 짓는 것이 관례다.

| 엔티티 | Repository |
| --- | --- |
| `Member` | `MemberRepository` |
| `Product` | `ProductRepository` |
| `TradeRequest` | `TradeRequestRepository` |

### MemberRepository

[repository/MemberRepository.java](../src/main/java/io/github/ysh011130/aboutjpa/repository/MemberRepository.java)

```java
public interface MemberRepository extends JpaRepository<Member, Long> {
}
```

| 자리 | 넣는 것 | 여기서는 |
| --- | --- | --- |
| 첫 번째 | 다룰 엔티티 | `Member` |
| 두 번째 | 그 엔티티의 기본 키 타입 | `Long` (`id`의 타입) |

구현 클래스는 만들지 않는다. 서버가 켜질 때 **Spring Data JPA가 구현을 알아서 만들어 빈으로 등록**한다.<br>
그래서 `@Repository`도 붙이지 않아도 된다.

## 상속받은 메서드

`JpaRepository`에는 저장, 조회, 삭제 같은 메서드가 **이미 선언돼 있고, 구현도 Spring Data JPA가 만들어 두었다.**<br>
그래서 `MemberRepository`는 아무것도 적지 않아도 상속받은 아래 메서드를 바로 쓸 수 있다.

| 메서드 | 하는 일 | 돌려주는 것 |
| --- | --- | --- |
| `save(member)` | 저장 | 저장된 `Member` |
| `findById(id)` | id로 하나 조회 | `Optional<Member>` |
| `findAll()` | 전부 조회 | `List<Member>` |
| `count()` | 개수 | `long` |
| `existsById(id)` | 있는지 확인 | `boolean` |
| `deleteById(id)` | id로 삭제 | 없음 |
| `delete(member)` | 엔티티로 삭제 | 없음 |

### 메서드마다 나가는 SQL

```sql
-- MySQL 기준

-- save(member): id가 없는 새 회원
insert into member (discord_id, discord_name, ...) values (?, ?, ...);

-- findById(1L)
select * from member where id = 1;

-- findAll()
select * from member;

-- count()
select count(*) from member;

-- deleteById(1L): 먼저 조회한 뒤 삭제
select * from member where id = 1;
delete from member where id = 1;
```

> 실제 로그에는 `*` 대신 컬럼 이름이 전부 나온다.

### findById와 Optional

`findById`는 그 id의 회원이 **없을 수도 있어서** `Member`가 아니라 `Optional<Member>`를 돌려준다.

```java
Member member = memberRepository.findById(1L)
        .orElseThrow(() -> new IllegalArgumentException("회원이 없습니다."));
```

`Optional`은 "값이 있을 수도, 없을 수도 있다"를 나타내는 상자다.<br>
`orElseThrow`로 없으면 예외를 던지게 해서, `null`을 그대로 쓰다가 에러가 나는 걸 막는다.

### 수정은?

`update` 메서드는 따로 없다.<br>
조회한 엔티티의 값을 바꾸기만 하면 JPA가 알아서 `update`를 보낸다. 이 원리는 06. 영속성 컨텍스트에서 다룬다.

```java
Member member = memberRepository.findById(1L).orElseThrow();
member.changeGameNickname("새닉네임");   // 이것만으로 update가 나간다 (06에서 설명)
```

## 이름 규칙으로 만드는 메서드

상속받은 메서드로는 **id로만** 찾을 수 있다. `discordId`로 회원을 찾고 싶다면 메서드를 직접 선언한다.

```java
public interface MemberRepository extends JpaRepository<Member, Long> {

    Optional<Member> findByDiscordId(String discordId);
}
```

구현은 쓰지 않는다. Spring Data JPA가 **메서드 이름을 해석해서** 쿼리를 만든다.

| 이름 부분 | 뜻 |
| --- | --- |
| `find` | 조회한다 |
| `By` | 조건은 이 뒤에 온다 |
| `DiscordId` | `discordId` 필드가 같은 것 |

```sql
-- MySQL 기준
select * from member where discord_id = ?;
```

이 규칙을 따르는 메서드를 **쿼리 메서드**라고 한다. 규칙 자세히는 09. 쿼리 메서드와 JPQL에서 다룬다.

> 직접 저장하고 조회해서 SQL이 나가는 것을 확인하는 건 08. JPA 테스트에서 테스트 코드로 해본다.

---

[← 이전: 기본 키 생성](04-기본-키-생성.md) | [다음: 영속성 컨텍스트 →](06-영속성-컨텍스트.md)
