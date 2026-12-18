# Spring 테스트 수업 복습 가이드

## 목차

- **[첫 번째 수업 · Spring 테스트와 JUnit 5](#day1)**
  - [처음 실행하기](#start)
  - [1. 테스트가 실수를 잡아내는지 확인하기](#section-1)
  - [2. 무엇을 확인할지에 따라 검증 메서드 고르기](#section-2)
  - [3. 커피 주문을 테스트 케이스로 나누기](#section-3)
  - [4. JUnit이 테스트를 실행하는 과정 관찰하기](#section-4)
  - [5. Spring이 필요한 테스트 구분하기](#section-5)
  - [복습을 마치기 전에](#review-1)

- **[두 번째 수업 · Spring Data JPA와 Mockito](#day2)**
  - [오늘의 실행 순서](#run-tests)
  - [6. 저장소에서 직접 저장하고 다시 읽기](#section-6)
  - [7. 결제 예제로 Stub, Spy, Mock 구분하기](#section-7)
  - [8. 회원 서비스에서 예외가 발생한 지점 확인하기](#section-8)
  - [9. 다음 수업 준비 · 회원 가입 요청 따라가기](#section-9)
  - [두 번째 수업 복습 체크리스트](#review-2)

<a id="day1"></a>

## 첫 번째 수업 · Spring 테스트의 이해와 JUnit 5 기초

**계산기가 덧셈 대신 뺄셈을 해도 내 테스트가 통과할 수 있을까요?** 수업에서 만든 계산기로 먼저 확인해 봅시다. 이어서 사람의 이름과 커피 주문을 검증하고, 마지막에는 JUnit이 테스트를 어떤 순서로 실행하는지 관찰합니다.

[노션 수업 자료](https://calm-individual-12a.notion.site/Spring-TDD-437c6b70982880a08dd8deddafa78693) 중 [① Spring 테스트의 이해](https://calm-individual-12a.notion.site/Spring-74cc6b7098288291827f019bcadc33a9)와 [② JUnit 5 기초](https://calm-individual-12a.notion.site/JUnit-5-922c6b70982883739a1a81562fb9f392)를 복습합니다.

<a id="start"></a>

## 처음 실행하기

1. JDK 17을 준비하고 IntelliJ에서 `build.gradle`이 있는 폴더를 열어 Gradle 동기화를 마칩니다.
2. [CalculatorTest.java](src/test/java/com/codeit/codeitspringtestexample/junit/basic/CalculatorTest.java)에서 `additionTest()` 왼쪽의 ▶를 눌러 한 메서드만 실행합니다. 클래스 옆의 ▶를 누르면 이 파일의 테스트를 모두 실행합니다. 애플리케이션을 미리 켤 필요는 없습니다.
3. 실행 창에서 **2와 3을 더하면 5가 된다**를 찾으세요. `@Test`는 실행할 테스트를 표시하고, `@DisplayName`은 결과 창에 보여 줄 설명을 정합니다.

터미널에서는 프로젝트 최상위 폴더에서 실행하세요. Windows PowerShell에서는 `./gradlew` 자리에 `.\gradlew.bat`을 사용합니다.

```bash
# 계산기 테스트 한 개
./gradlew test --tests '*CalculatorTest.additionTest'

# 생명주기 실습에서 출력까지 다시 보기
./gradlew test --tests '*SampleLifecycleTest2' --rerun-tasks --info

# 전체 테스트
./gradlew test
```

전체 실행 후 `BUILD SUCCESSFUL`을 확인하고 브라우저에서 `build/reports/tests/test/index.html`을 열어 보세요. 첫 수업의 21개와 두 번째 수업의 24개를 합쳐 총 45개 테스트가 실행됩니다. `UP-TO-DATE`가 나오면 이전 결과를 재사용한 것입니다. 다시 실행하려면 명령 끝에 `--rerun-tasks`를 붙이세요.

> **교안과 버전이 달라 보여도 괜찮아요.** 교안의 JUnit 5 기초에서 배우는 Jupiter API를 사용합니다. 이 프로젝트의 Spring Boot 설정이 선택한 JUnit Jupiter 버전은 6.1.3입니다. 별도로 버전을 바꿀 필요는 없습니다. Jupiter는 코드에 쓰는 `@Test`와 검증 메서드를 제공하고, JUnit Platform은 Gradle 등이 테스트를 찾아 실행할 수 있게 합니다. [build.gradle](build.gradle)의 마지막 부분에서 `useJUnitPlatform()`을 찾아보세요.

<a id="section-1"></a>

## 1. 테스트가 실수를 잡아내는지 확인하기

[Calculator](src/test/java/com/codeit/codeitspringtestexample/junit/basic/Calculator.java)와 [CalculatorTest](src/test/java/com/codeit/codeitspringtestexample/junit/basic/CalculatorTest.java)를 나란히 엽니다. 수업 예제를 한곳에서 읽을 수 있도록 계산기와 주문 객체도 `src/test/java`에 두었습니다.

| 단계 | 스스로 물어볼 질문 | 덧셈 예제 |
| --- | --- | --- |
| Given · 준비 | 어떤 객체와 입력이 필요한가요? | 계산기와 정수 2, 3 |
| When · 실행 | 어떤 동작을 확인하나요? | `calculator.sum(num1, num2)` |
| Then · 검증 | 어떤 결과여야 통과하나요? | `assertEquals(5, actual)` |

**직접 실패시켜 보기** — `Calculator.sum()`의 `return a + b;`를 잠시 `return a - b;`로 바꾸고 `additionTest()`를 실행하세요. 실패 메시지에서 기대값(expected) **5**와 실제값(actual) **-1**을 찾은 뒤, 반드시 `+`로 되돌리고 다시 실행하세요.

처음 질문으로 돌아가 봅시다. 테스트에서도 똑같이 `num1 - num2`로 기대값을 계산했다면 양쪽 모두 -1이라 통과합니다. 그래서 예제에서는 문제를 읽고 미리 구한 5를 적었습니다. 또 7에 0을 더하거나 빼면 모두 7이므로, 0을 더하는 테스트만으로는 이 실수를 발견할 수 없습니다.

<a id="section-2"></a>

## 2. 무엇을 확인할지에 따라 검증 메서드 고르기

[BasicAssertionsExample](src/test/java/com/codeit/codeitspringtestexample/junit/basic/BasicAssertionsExample.java)에서 각 테스트의 마지막 줄을 먼저 읽어 보세요. `Assertions.assertEquals`와 계산기 테스트의 `assertEquals`는 같은 메서드입니다. 계산기에서는 파일 상단의 `import static`으로 클래스 이름을 생략했습니다.

| 확인할 내용 | 사용할 메서드 | 예제에서 통과하는 이유 |
| --- | --- | --- |
| 정확한 값 | `assertEquals(expected, actual)` | 3과 5의 합이 8입니다. |
| 참이어야 하는 조건 | `assertTrue(condition)` | 두 음수의 합이 0보다 작습니다. |
| 관련된 여러 결과 | `assertAll(...)` | 이름, 성, 전체 이름이 각각 예상과 같습니다. |
| 발생해야 하는 예외 | `assertThrows(예외타입, 실행할 코드)` | 나이 조회가 지정한 예외를 던집니다. |

[Person](src/test/java/com/codeit/codeitspringtestexample/junit/basic/entity/Person.java)의 `getAge()`는 의도적으로 예외를 던집니다. `assertThrows`는 `() -> person.getAge()`를 받아 직접 실행합니다. 그래서 이 예제는 **When과 Then이 한 줄**입니다. 예외가 발생하지 않거나 예상과 다른 종류의 예외가 발생하면 실패합니다.

<a id="section-3"></a>

## 3. 커피 주문을 테스트 케이스로 나누기

[StampCalculatorTest](src/test/java/com/codeit/codeitspringtestexample/junit/basic/StampCalculatorTest.java)의 `@DisplayName`만 읽고 아래 두 메서드 중 어느 쪽을 호출할지 골라 보세요. 그런 다음 [StampCalculator](src/test/java/com/codeit/codeitspringtestexample/junit/basic/StampCalculator.java)와 답을 맞춰 봅니다.

| 확인할 질문 | 메서드 | 입력 → 기대값 |
| --- | --- | --- |
| 이번 주문으로 몇 개를 받나요? | `calculateEarnedStampCount` | 빈 주문 → 0개, 한 종류 4잔 → 4개, 두 종류 2잔과 3잔 → 5개 |
| 적립 후 총 몇 개를 갖게 되나요? | `calculateStampCount` | 보유 3개에 5개 적립 → 8개, 보유 3개에 0개 적립 → 3개 |

[Order](src/test/java/com/codeit/codeitspringtestexample/junit/basic/entity/Order.java)는 주문 한 건이고 [OrderCoffee](src/test/java/com/codeit/codeitspringtestexample/junit/basic/entity/OrderCoffee.java)는 그 안의 메뉴 한 종류입니다. `setQuantity(4)`는 잔 수만 정합니다. `order.addOrderCoffee(coffee)` 또는 `coffee.addOrder(order)` 중 한쪽을 호출하면 양쪽이 연결됩니다.

**혼자 해 보기** — 한 종류를 4잔 주문한 테스트를 복사해 메서드 이름과 설명을 바꾸세요. 이번에는 두 종류를 각각 1잔씩 주문합니다. 빈 주문으로 시작해 항목 두 개를 넣고, 실행 전에 기대값을 적어 보세요.

<details>
<summary>답과 한 가지 더 생각할 점</summary>

총 2잔이므로 2개입니다. 그런데 메뉴 종류만 세어도 2가 나옵니다. 두 번째 메뉴를 3잔으로 바꾸면 총 4잔이 되므로, 종류 수를 잘못 세는 코드까지 걸러낼 수 있습니다.

</details>

<a id="section-4"></a>

## 4. JUnit이 테스트를 실행하는 과정 관찰하기

이 단계에서는 **클래스 전체**를 실행합니다. 콘솔 출력은 실행 과정을 관찰하는 도구입니다. 출력 내용이 예상과 달라도 별도의 단언이 없으면 JUnit이 그 차이를 판정하지 않습니다.

1. [SampleLifecycleTest2](src/test/java/com/codeit/codeitspringtestexample/junit/basic/SampleLifecycleTest2.java)에서 테스트가 3개일 때 준비와 정리가 몇 번 실행될지 적어 보세요.
2. [SampleLifecycleTest](src/test/java/com/codeit/codeitspringtestexample/junit/basic/SampleLifecycleTest.java)에서 두 번 출력되는 `counter`를 확인하세요. `PER_CLASS`는 객체 하나를 공유해 **1, 2**가 출력됩니다. 잠시 기본값인 `PER_METHOD`로 바꾸면 매번 새 객체에서 시작해 **1, 1**이 됩니다. 비교 후 원래 설정으로 돌려놓으세요.
3. 메서드 이름만 보고 `test1`이 먼저 실행된다고 가정하지 마세요. 혼자 실행해도 통과하도록 각 테스트에서 필요한 값을 준비합니다.

```text
@BeforeAll                     클래스 전체에서 한 번
    @BeforeEach → 테스트 하나 → @AfterEach
    @BeforeEach → 테스트 하나 → @AfterEach
    @BeforeEach → 테스트 하나 → @AfterEach
@AfterAll                      클래스 전체에서 한 번
```

<a id="section-5"></a>

## 5. Spring이 필요한 테스트 구분하기

[Spring Boot 테스트](src/test/java/com/codeit/codeitspringtestexample/CodeitSpringTestExampleApplicationTests.java)와 계산기 테스트를 각각 실행하고 시작 로그를 비교하세요.

- **계산기 단위 테스트**는 직접 만든 계산기 객체 하나로 결과를 확인합니다. Spring을 시작할 필요가 없어 작은 변경을 빠르게 확인할 수 있습니다.
- **컨텍스트 로딩 테스트**는 `@SpringBootTest`를 사용합니다. Spring이 [애플리케이션 설정](src/main/java/com/codeit/codeitspringtestexample/CodeitSpringTestExampleApplication.java)을 읽고 필요한 객체를 준비하다 실패하면 `contextLoads()` 본문에 도달하기 전에 테스트가 실패합니다. 통과하면 이 환경에서 설정을 불러올 수 있다는 뜻입니다. 계산 결과는 별도의 단위 테스트로 확인합니다.
- **순서 관찰**도 같은 파일에서 합니다. `@TestMethodOrder(MethodOrderer.OrderAnnotation.class)`가 `@Order`의 작은 번호부터 실행하도록 지정합니다. 콘솔에서 `contextLoads → test2 → test → test3` 순서를 찾아보세요. 이 순서는 출력 관찰용이며 각 메서드는 앞 테스트가 남긴 값에 의존하지 않습니다.

<a id="review-1"></a>

## 복습을 마치기 전에

- [ ] 덧셈을 뺄셈으로 바꿨을 때 어떤 테스트가 실패하고 왜 실패하는지 설명할 수 있다.
- [ ] 주문의 잔 수를 바꿔 Given, When, Then으로 테스트 하나를 작성할 수 있다.
- [ ] 예외가 발생했는데도 테스트가 통과하는 이유를 설명할 수 있다.
- [ ] `@BeforeEach`의 실행 횟수와 `PER_CLASS`의 카운터 변화를 예측할 수 있다.
- [ ] 실습용 변경을 원래대로 돌리고 전체 테스트를 다시 실행했다.

---

<a id="day2"></a>

## 두 번째 수업 · Spring Data JPA와 Mockito로 서비스 테스트하기

**같은 이메일을 두 번 등록하면 누가 막을까요?** 서비스는 저장 전에 중복을 검사합니다. 서비스를 거치지 않고 저장소를 직접 호출해도 DB에는 고유 제약이 있습니다. 두 규칙을 어떤 테스트로 각각 확인할지 생각하며 시작하세요.

교안은 [③ Spring Data JPA 테스트](https://calm-individual-12a.notion.site/Spring-Data-JPA-256c6b709828834fb632010d7259060c), [④ Mockito 기초](https://calm-individual-12a.notion.site/Mockito-68fc6b709828822db57c0183079558ed), [⑤ Spring 서비스 계층 테스트](https://calm-individual-12a.notion.site/Spring-0efc6b709828834ebb0c015e15adf927) 순서로 참고하세요. 마지막에는 수업에서 작성한 회원 가입 컨트롤러까지 읽어 봅니다.

<a id="run-tests"></a>

### 오늘의 실행 순서

먼저 각 클래스에서 한 메서드의 `@DisplayName`을 읽고 **어떤 값이 돌아올지, 어디까지 호출될지** 적어 봅니다. 실행한 뒤에는 Given과 Then을 연결해 보세요.

| 순서 | 열어 볼 테스트 | 실제로 실행하는 코드 | 먼저 확인할 질문 |
| --- | --- | --- | --- |
| 1 | [MemberRepositoryTest](src/test/java/com/codeit/codeitspringtestexample/member/repository/MemberRepositoryTest.java) · 6개 | JPA 저장소와 H2 | 어떤 SQL이 실행되고 어떤 회원이 조회될까? |
| 2 | [CheckoutSpyTest](src/test/java/com/codeit/codeitspringtestexample/openapi/service/CheckoutSpyTest.java) · 1개 | 결제 서비스와 직접 만든 Spy | 결제사가 받은 요청은 어떤 순서로 남을까? |
| 3 | [CheckoutServiceTest](src/test/java/com/codeit/codeitspringtestexample/openapi/service/CheckoutServiceTest.java) · 6개 | 결제 서비스와 Mock 결제사 | 승인이 실패하면 확정 요청도 보낼까? |
| 4 | [MemberServiceTest](src/test/java/com/codeit/codeitspringtestexample/member/service/MemberServiceTest.java) · 11개 | 회원 서비스와 Mock 저장소 | 이메일이 중복되면 전화번호까지 검사할까? |

IntelliJ에서 클래스 왼쪽의 ▶를 사용하거나 아래 명령을 한 줄씩 실행하세요. [Gradle 설정](build.gradle)에 내장 DB인 H2가 들어 있어 별도 DB 설치가 필요 없습니다. 결제 테스트도 실제 결제사에 연결되지 않습니다.

```bash
# SQL과 함께 저장소 테스트 보기
./gradlew test --tests '*MemberRepositoryTest' --rerun-tasks --info

# 같은 결제 흐름을 직접 만든 대역과 Mockito로 비교하기
./gradlew test --tests '*CheckoutSpyTest' --tests '*CheckoutServiceTest'

# 회원 가입, 수정, 조회, 삭제 규칙 확인하기
./gradlew test --tests '*MemberServiceTest'

# 복습이 끝나면 전체 테스트를 실행하고 JavaDoc 만들기
./gradlew test javadoc
```

아래 두 파일은 명령 실행 후 브라우저로 열 수 있습니다. 클래스 이름을 검색하면 원하는 예제를 찾기 쉽습니다.

- `build/reports/tests/test/index.html`에서 마지막 실행의 성공·실패와 출력을 확인합니다.
- `build/docs/javadoc/index.html`에서 클래스, 필드, 테스트 메서드 설명을 읽습니다.

<a id="section-6"></a>

### 6. 저장소에서 직접 저장하고 다시 읽기

[Member](src/main/java/com/codeit/codeitspringtestexample/member/entity/Member.java)의 필드와 [MemberRepository](src/main/java/com/codeit/codeitspringtestexample/member/repository/MemberRepository.java)의 메서드 이름을 대조하세요. `findByEmail`의 Email은 엔티티의 `email`에 대응합니다. [객체 생성 예시](src/main/java/com/codeit/codeitspringtestexample/TestExample.java)에서 저장 전 회원과 이미 가입한 회원의 ID 차이도 살펴보세요.

**첫 번째 실습**에서는 `save_and_find_by_id()`에 중단점을 두고 한 줄씩 따라갑니다.

| 코드 | 관찰할 변화 |
| --- | --- |
| `newMember(...)` | 새 회원의 ID는 아직 `null`입니다. |
| `save(member)` | 이 예제에서는 JPA가 UUID를 발급합니다. 처음부터 임의의 ID를 넣으면 기존 회원으로 판단할 수 있습니다. |
| `flush()` | 대기 중인 변경을 SQL로 실행합니다. 아직 롤백할 수 있습니다. |
| `clear()` | JPA가 기억하던 객체를 1차 캐시에서 비웁니다. DB의 행은 남습니다. |
| `findById(...)` | SQL 로그에서 SELECT를 찾으세요. 같은 ID의 회원을 새 자바 객체로 읽습니다. |

`@DataJpaTest`는 이 프로젝트에서 JPA 관련 구성과 H2를 준비하고 테스트마다 기본적으로 롤백합니다. `clear()`는 저장 전 변경까지 버릴 수 있어 **먼저 flush하고 그다음 clear**합니다. 이 순서는 DB 재조회를 관찰하는 실습에 필요합니다. 모든 조회 앞에 두 줄을 넣을 필요는 없습니다.

**두 번째 실습**에서는 `duplicate_email_fails_on_flush()`를 실행하세요. 전화번호는 다르고 이메일만 같습니다. `saveAndFlush()`가 INSERT를 실행할 때 H2가 중복을 거절합니다. SQL 오류 로그가 보여도 `assertThrows`가 예상한 예외를 받으면 테스트는 성공합니다. 두 번째 이메일을 잠시 다르게 바꾸면 어떤 이유로 테스트가 실패할까요?

목록 조회도 확인해 보세요. `findAll_should_return_member_if_exists()`에서는 AssertJ의 `extracting`으로 이메일만 꺼냅니다. `containsExactlyInAnyOrder`는 순서와 무관하게 두 주소가 각각 한 번씩 있는지 검사합니다. 인원수만 확인하면 다른 회원 두 명이 조회되는 실수를 놓칠 수 있습니다.

<a id="section-7"></a>

### 7. 결제 예제로 Stub, Spy, Mock 구분하기

[CheckoutService.pay()](src/main/java/com/codeit/codeitspringtestexample/openapi/service/CheckoutService.java)는 금액을 검사하고 [PaymentGateway](src/main/java/com/codeit/codeitspringtestexample/openapi/integration/PaymentGateway.java)에 승인(`authorize`)을 요청합니다. 승인 번호를 받으면 그 번호로 결제를 확정(`capture`)합니다.

- **Stub**은 미리 정한 결과를 돌려줍니다. [StubMemberService](src/main/java/com/codeit/codeitspringtestexample/member/service/StubMemberService.java)는 입력과 관계없이 정해 둔 회원 정보를 반환하고 ID만 새로 만듭니다.
- **직접 만든 Spy**는 호출을 기록합니다. [SpyPaymentGateway](src/main/java/com/codeit/codeitspringtestexample/openapi/integration/SpyPaymentGateway.java)의 `calls` 목록에서 승인과 확정의 순서를 읽어 보세요.
- **Mockito Mock**에는 필요한 응답을 지정하고 호출 기록을 검증할 수 있습니다. `@ExtendWith(MockitoExtension.class)`가 Mockito를 준비하고, `@Mock`으로 만든 결제사를 `@InjectMocks`가 실제 서비스에 넣어 줍니다.

`authorize_then_capture_once_each()`의 Given과 Then을 나란히 놓아 보세요.

```java
// Given · 승인 요청이 들어오면 어떤 번호를 돌려줄지 정합니다.
when(paymentGateway.authorize(anyString(), anyLong())).thenReturn("SUC-001");

// When · 실제 서비스가 금액을 검사하고 결제사에 요청합니다.
String authId = checkoutService.pay("USER-001", 100_000);

// Then · 반환값과 결제 확정에 전달한 번호를 각각 검사합니다.
assertEquals("SUC-001", authId);
verify(paymentGateway, times(1)).capture("SUC-001");
```

`doNothing()`은 반환값이 없는 메서드의 동작을 지정합니다. 일반 Mock의 void 메서드는 기본적으로 아무 일도 하지 않으므로 수업 예제에서 그 줄을 잠시 빼도 통과합니다. 반면 서비스에서 `capture(authId)`를 빼면 `verify`가 실패합니다. **동작을 정하는 일과 실제로 호출됐는지 확인하는 일**의 차이입니다.

| 입력 또는 상황 | 예상 결과 | 살펴볼 코드 |
| --- | --- | --- |
| -100원, 0원 | 승인과 확정 모두 0회 | `never()` |
| 1원 | 승인 후 확정 | `one_is_allowed()` |
| 승인 서버 오류 | 서비스가 예외를 바꾸고 확정은 생략 | `thenThrow`, `assertThrows` |
| 사용자 A와 B | 각자 다른 승인 번호로 확정 | `doAnswer` 안의 `getArgument(0)` |

**직접 바꿔 보기** — 금액 검사에서 `amount <= 0`을 잠시 `amount < 0`으로 바꾸세요. 음수 테스트는 통과하는데 0원 테스트는 왜 실패할까요? 확인 후 등호를 복구하세요.

<a id="section-8"></a>

### 8. 회원 서비스에서 예외가 발생한 지점 확인하기

[MemberService](src/main/java/com/codeit/codeitspringtestexample/member/service/MemberService.java)와 [MemberServiceTest](src/test/java/com/codeit/codeitspringtestexample/member/service/MemberServiceTest.java)를 함께 여세요. 이번에는 DB 없이 저장소의 응답을 테스트가 정합니다. 조회 결과가 `Optional.empty()`일 때 가입에서는 중복 검사를 통과하고, ID 조회에서는 회원을 찾지 못했다는 예외가 발생합니다.

| 가입 시나리오 | 이메일 조회 | 전화번호 조회 | 저장 |
| --- | --- | --- | --- |
| 성공 | 빈 결과 | 빈 결과 | 1회 |
| 이메일 중복 | 기존 회원 | 호출 안 함 | 0회 |
| 전화번호 중복 | 빈 결과 | 기존 회원 | 0회 |

**수업에서 만난 오류 재현하기** — `createMember_Exists_Phone()`에서 이메일 조회 결과를 잠시 `Optional.of(existingMember())`로 바꿔 보세요. 전화번호를 검사하기 전에 이메일 예외가 발생합니다. 두 예외의 타입은 모두 `RuntimeException`이어서 타입만 검사하면 차이를 놓칩니다. 테스트에서 메시지와 실제 호출을 함께 확인하는 이유입니다. 실습 후 `Optional.empty()`로 복구하세요.

| Mockito 메시지 | 가장 먼저 볼 곳 |
| --- | --- |
| `UnnecessaryStubbingException` | 미리 지정한 응답을 실제로 사용했나요? 앞선 검사에서 멈추거나 인자가 달라졌는지 확인하세요. |
| `Wanted but not invoked` | `verify`가 기대한 메서드와 인자를 실제 호출 기록과 비교하세요. |
| 예상했던 문자열 조회와 다른 결과 | `anyString()`은 null과 일치하지 않습니다. 수정 요청에 생략한 필드가 있는지 확인하세요. |

이제 `update_member_test()`에서 요청과 기존 회원을 구분해 보세요. 요청에는 새 이름과 전화번호만 있고 기존 회원에는 이메일도 있습니다. Mock이 `save(original)`에서 원본을 반환해야 서비스가 원본에 실제로 반영한 값을 볼 수 있습니다. 이름을 바꾸는 줄을 잠시 빼면 어떤 단언에서 실패하는지 확인하세요.

> 수업 코드의 수정 규칙에서는 바꾸지 않을 항목을 null로 보냅니다. 중복 조회가 원본 조회보다 먼저 실행되고 본인도 조회 대상에 포함되므로, 기존 이메일이나 전화번호를 그대로 보내면 중복으로 판단할 수 있습니다.

삭제 메서드는 반환값이 없습니다. `delete_member_test()`와 `delete_member_exception_test()`에서 조회 성공 시 `delete`가 한 번, 실패 시 0번 호출되는지 비교하세요.

**여기서 한 번 정리하기** — 저장소 테스트는 H2에 SQL을 실행하며 각 테스트 끝에 기본적으로 롤백됩니다. 서비스 단위 테스트는 Mockito가 객체를 직접 만들기 때문에 서비스에 `@Transactional`이 있어도 실제 커밋이나 롤백을 검증하지 않습니다. `verify(...).save(...)`가 알려 주는 것은 서비스가 저장을 요청했다는 사실입니다.

<a id="section-9"></a>

### 9. 다음 수업 준비 · 회원 가입 요청 따라가기

[MemberController.postMember()](src/main/java/com/codeit/codeitspringtestexample/member/controller/MemberController.java)에서 수업을 마쳤습니다. 이번에는 아래 흐름을 코드에서 찾아보는 것까지 진행하세요.

1. `POST /members`로 전달한 JSON을 `@RequestBody`가 [MemberPostDto](src/main/java/com/codeit/codeitspringtestexample/member/dto/MemberPostDto.java)로 읽습니다. `@Valid`가 이름, 이메일, 전화번호의 조건을 확인합니다.
2. [MemberMapper](src/main/java/com/codeit/codeitspringtestexample/member/mapper/MemberMapper.java)가 입력값을 `Member`로 옮깁니다. 가입 요청에는 ID가 없습니다.
3. `createMember()`가 중복을 검사하고 저장된 회원을 반환합니다.
4. 컨트롤러가 저장된 UUID로 `/members/{id}`를 만들고 `201 Created` 응답의 `Location` 헤더에 넣습니다. 본문은 비어 있으므로 [MemberResponseDto](src/main/java/com/codeit/codeitspringtestexample/member/dto/MemberResponseDto.java)는 여기서 사용하지 않습니다.

수정·조회·삭제 메서드에는 아직 HTTP 경로가 연결되지 않았습니다. 컨트롤러 테스트는 다음 수업에서 이어갑니다.

<a id="review-2"></a>

### 두 번째 수업 복습 체크리스트

- [ ] 같은 중복 이메일을 저장소와 서비스에서 각각 어떻게 검증하는지 설명할 수 있다.
- [ ] `flush()` 후에도 테스트가 끝나면 데이터가 사라지는 이유를 설명할 수 있다.
- [ ] 결제 승인 실패 시 어떤 호출을 `never()`로 검증할지 정할 수 있다.
- [ ] 전화번호 중복 테스트에 필요한 이메일 조회 결과를 직접 작성할 수 있다.
- [ ] 가입 응답의 `Location`에 쓰이는 ID가 어디서 오는지 찾았다.
- [ ] 실습 중 바꾼 코드를 복구하고 전체 테스트를 다시 실행했다.
