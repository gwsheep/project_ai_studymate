# StudyMate Lite

Spring Boot와 Thymeleaf로 만든 개인 공부 대시보드입니다. 로그인 없이 한 화면에서 학습 과제를 등록하고, 목록 조회, 완료 처리, 우선순위 과제 확인까지 처리합니다.

## 기술 스택

- Java 21
- Spring Boot 3.2.12
- Spring Web
- Spring Data JPA
- Spring Validation
- Thymeleaf
- H2 Database
- Gradle Wrapper

## 현재 구조

```text
src/main/java/com/studymate/lite
├── StudyMateLiteApplication.java
├── common
│   └── exception
│       ├── GlobalExceptionHandler.java
│       └── TaskNotFoundException.java
├── config
│   └── SeedDataConfig.java
└── task
    ├── controller
    │   └── TaskController.java
    ├── dto
    │   ├── TaskCreateRequest.java
    │   └── TaskView.java
    ├── entity
    │   ├── Task.java
    │   └── TaskStatus.java
    ├── repository
    │   └── TaskRepository.java
    ├── service
    │   └── TaskService.java
    └── support
        └── TaskMapper.java

src/main/resources
├── application.yml
├── static/css/app.css
└── templates/dashboard.html

src/test/java/com/studymate/lite/task
├── controller
│   └── TaskControllerTest.java
└── service
    └── TaskServiceTest.java
```

## 리팩토링 결과

현재 구조는 아래 6단계 리팩토링까지 반영된 상태입니다.

1. `task` 도메인 내부를 `controller/service/repository/dto/entity/support`로 분리
2. 샘플 데이터 시딩을 `StudyMateLiteApplication`에서 `config/SeedDataConfig`로 분리
3. `TaskNotFoundException`, `GlobalExceptionHandler` 도입으로 예외 처리 분리
4. 조회용 DTO `TaskView`와 `TaskMapper` 도입으로 엔티티 직접 노출 축소
5. 서비스 메서드 이름과 내부 private 메서드 정리
6. 서비스/컨트롤러 테스트 추가

## 실행 흐름

1. `GET /` 요청을 [TaskController.java](/home/jaekw/lab/codex/devgwon/pro/study-mate/src/main/java/com/studymate/lite/task/controller/TaskController.java:25)가 받습니다.
2. 컨트롤러가 `taskForm`, `todayTop3`, `tasks` 모델을 구성합니다.
3. [TaskService.java](/home/jaekw/lab/codex/devgwon/pro/study-mate/src/main/java/com/studymate/lite/task/service/TaskService.java:26)가 리포지토리 조회 결과를 `TaskView`로 변환합니다.
4. [dashboard.html](/home/jaekw/lab/codex/devgwon/pro/study-mate/src/main/resources/templates/dashboard.html:1)이 서버 사이드 렌더링됩니다.
5. `POST /tasks`는 `TaskCreateRequest` 검증 후 저장합니다.
6. `POST /tasks/{taskId}/complete`는 과제를 완료 처리합니다.
7. 과제가 없으면 `TaskNotFoundException`이 발생하고 `GlobalExceptionHandler`가 `/`로 리다이렉트합니다.

## 데이터 접근

- DB는 H2 인메모리입니다.
- 접근 계층은 [TaskRepository.java](/home/jaekw/lab/codex/devgwon/pro/study-mate/src/main/java/com/studymate/lite/task/repository/TaskRepository.java:6)의 Spring Data JPA입니다.
- 조회 결과는 서비스에서 DTO로 변환한 뒤 뷰에 전달합니다.
- `open-in-view: false`이므로 컨트롤러에서 지연 로딩에 의존하지 않습니다.
- 앱 시작 시 [SeedDataConfig.java](/home/jaekw/lab/codex/devgwon/pro/study-mate/src/main/java/com/studymate/lite/config/SeedDataConfig.java:10)가 샘플 데이터를 적재합니다.

## 실행

```bash
GRADLE_USER_HOME=.gradle-home ./gradlew bootRun
```

접속 주소:

- 앱: `http://localhost:8080`
- H2 콘솔: `http://localhost:8080/h2-console`

## 테스트와 빌드

추가된 테스트:

- [TaskServiceTest.java](/home/jaekw/lab/codex/devgwon/pro/study-mate/src/test/java/com/studymate/lite/task/service/TaskServiceTest.java:1)
- [TaskControllerTest.java](/home/jaekw/lab/codex/devgwon/pro/study-mate/src/test/java/com/studymate/lite/task/controller/TaskControllerTest.java:1)

검증 명령:

```bash
GRADLE_USER_HOME=.gradle-home ./gradlew test --no-daemon
GRADLE_USER_HOME=.gradle-home ./gradlew build --no-daemon
```

현재 작업 기준으로 위 두 명령은 모두 성공했습니다.

## 참고

- 현재는 서버 렌더링 기반 MVC 앱입니다.
- Git 저장소는 아직 초기화되지 않은 상태입니다.
- 요청하신 보조 문서는 [reamd.md](/home/jaekw/lab/codex/devgwon/pro/study-mate/reamd.md:1)에 따로 두었습니다.
