# Spring 테스트의 이해와 JUnit 5 기초

**계산기가 덧셈 대신 뺄셈을 해도 내 테스트가 통과할 수 있을까요?** 수업에서 만든 계산기로 먼저 확인해 봅시다. 이어서 사람의 이름과 커피 주문을 검증하고, 마지막에는 JUnit이 테스트를 어떤 순서로 실행하는지 관찰합니다.

[노션 수업 자료](https://calm-individual-12a.notion.site/Spring-TDD-437c6b70982880a08dd8deddafa78693) 중 [① Spring 테스트의 이해](https://calm-individual-12a.notion.site/Spring-74cc6b7098288291827f019bcadc33a9)와 [② JUnit 5 기초](https://calm-individual-12a.notion.site/JUnit-5-922c6b70982883739a1a81562fb9f392)를 복습합니다.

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

전체 실행 후 `BUILD SUCCESSFUL`을 확인하고 브라우저에서 `build/reports/tests/test/index.html`을 열어 보세요. 예제 원본 기준으로 6개 클래스에서 21개 테스트가 실행됩니다. `UP-TO-DATE`가 나오면 이전 결과를 재사용한 것입니다. 다시 실행하려면 명령 끝에 `--rerun-tasks`를 붙이세요.

> **교안과 버전이 달라 보여도 괜찮아요.** 교안의 JUnit 5 기초에서 배우는 Jupiter API를 사용합니다. 이 프로젝트의 Spring Boot 설정이 선택한 JUnit Jupiter 버전은 6.1.3입니다. 별도로 버전을 바꿀 필요는 없습니다. Jupiter는 코드에 쓰는 `@Test`와 검증 메서드를 제공하고, JUnit Platform은 Gradle 등이 테스트를 찾아 실행할 수 있게 합니다. [build.gradle](build.gradle)의 마지막 부분에서 `useJUnitPlatform()`을 찾아보세요.

## 1. 테스트가 실수를 잡아내는지 확인하기

[Calculator](src/test/java/com/codeit/codeitspringtestexample/junit/basic/Calculator.java)와 [CalculatorTest](src/test/java/com/codeit/codeitspringtestexample/junit/basic/CalculatorTest.java)를 나란히 엽니다. 수업 예제를 한곳에서 읽을 수 있도록 계산기와 주문 객체도 `src/test/java`에 두었습니다.

| 단계 | 스스로 물어볼 질문 | 덧셈 예제 |
| --- | --- | --- |
| Given · 준비 | 어떤 객체와 입력이 필요한가요? | 계산기와 정수 2, 3 |
| When · 실행 | 어떤 동작을 확인하나요? | `calculator.sum(num1, num2)` |
| Then · 검증 | 어떤 결과여야 통과하나요? | `assertEquals(5, actual)` |

**직접 실패시켜 보기** — `Calculator.sum()`의 `return a + b;`를 잠시 `return a - b;`로 바꾸고 `additionTest()`를 실행하세요. 실패 메시지에서 기대값(expected) **5**와 실제값(actual) **-1**을 찾은 뒤, 반드시 `+`로 되돌리고 다시 실행하세요.

처음 질문으로 돌아가 봅시다. 테스트에서도 똑같이 `num1 - num2`로 기대값을 계산했다면 양쪽 모두 -1이라 통과합니다. 그래서 예제에서는 문제를 읽고 미리 구한 5를 적었습니다. 또 7에 0을 더하거나 빼면 모두 7이므로, 0을 더하는 테스트만으로는 이 실수를 발견할 수 없습니다.

## 2. 무엇을 확인할지에 따라 검증 메서드 고르기

[BasicAssertionsExample](src/test/java/com/codeit/codeitspringtestexample/junit/basic/BasicAssertionsExample.java)에서 각 테스트의 마지막 줄을 먼저 읽어 보세요. `Assertions.assertEquals`와 계산기 테스트의 `assertEquals`는 같은 메서드입니다. 계산기에서는 파일 상단의 `import static`으로 클래스 이름을 생략했습니다.

| 확인할 내용 | 사용할 메서드 | 예제에서 통과하는 이유 |
| --- | --- | --- |
| 정확한 값 | `assertEquals(expected, actual)` | 3과 5의 합이 8입니다. |
| 참이어야 하는 조건 | `assertTrue(condition)` | 두 음수의 합이 0보다 작습니다. |
| 관련된 여러 결과 | `assertAll(...)` | 이름, 성, 전체 이름이 각각 예상과 같습니다. |
| 발생해야 하는 예외 | `assertThrows(예외타입, 실행할 코드)` | 나이 조회가 지정한 예외를 던집니다. |

[Person](src/test/java/com/codeit/codeitspringtestexample/junit/basic/entity/Person.java)의 `getAge()`는 의도적으로 예외를 던집니다. `assertThrows`는 `() -> person.getAge()`를 받아 직접 실행합니다. 그래서 이 예제는 **When과 Then이 한 줄**입니다. 예외가 발생하지 않거나 예상과 다른 종류의 예외가 발생하면 실패합니다.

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

## 5. Spring이 필요한 테스트 구분하기

[Spring Boot 테스트](src/test/java/com/codeit/codeitspringtestexample/CodeitSpringTestExampleApplicationTests.java)와 계산기 테스트를 각각 실행하고 시작 로그를 비교하세요.

- **계산기 단위 테스트**는 직접 만든 계산기 객체 하나로 결과를 확인합니다. Spring을 시작할 필요가 없어 작은 변경을 빠르게 확인할 수 있습니다.
- **컨텍스트 로딩 테스트**는 `@SpringBootTest`를 사용합니다. Spring이 [애플리케이션 설정](src/main/java/com/codeit/codeitspringtestexample/CodeitSpringTestExampleApplication.java)을 읽고 필요한 객체를 준비하다 실패하면 `contextLoads()` 본문에 도달하기 전에 테스트가 실패합니다. 통과하면 이 환경에서 설정을 불러올 수 있다는 뜻입니다. 계산 결과는 별도의 단위 테스트로 확인합니다.
- **순서 관찰**도 같은 파일에서 합니다. `@TestMethodOrder(MethodOrderer.OrderAnnotation.class)`가 `@Order`의 작은 번호부터 실행하도록 지정합니다. 콘솔에서 `contextLoads → test2 → test → test3` 순서를 찾아보세요. 이 순서는 출력 관찰용이며 각 메서드는 앞 테스트가 남긴 값에 의존하지 않습니다.

## 복습을 마치기 전에

- [ ] 덧셈을 뺄셈으로 바꿨을 때 어떤 테스트가 실패하고 왜 실패하는지 설명할 수 있다.
- [ ] 주문의 잔 수를 바꿔 Given, When, Then으로 테스트 하나를 작성할 수 있다.
- [ ] 예외가 발생했는데도 테스트가 통과하는 이유를 설명할 수 있다.
- [ ] `@BeforeEach`의 실행 횟수와 `PER_CLASS`의 카운터 변화를 예측할 수 있다.
- [ ] 실습용 변경을 원래대로 돌리고 전체 테스트를 다시 실행했다.
