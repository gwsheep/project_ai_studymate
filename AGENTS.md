# AGENTS

## 목적

이 저장소는 작은 Spring Boot MVC 애플리케이션을 기능 변경 없이 점진적으로 리팩토링하는 연습용 프로젝트다.

## 현재 상태

- 패키지 구조 분리 완료
- 시딩 책임 분리 완료
- 도메인 예외 및 전역 예외 처리 추가 완료
- 조회 DTO 경계 추가 완료
- 서비스 메서드명과 내부 구조 정리 완료
- 기본 서비스/컨트롤러 테스트 추가 완료

## 현재 아키텍처

- 진입점: `StudyMateLiteApplication`
- 시딩: `config/SeedDataConfig`
- 공통 예외: `common/exception`
- Task 도메인:
  - `controller`
  - `service`
  - `repository`
  - `dto`
  - `entity`
  - `support`

## 주요 흐름

- `GET /`:
  - `TaskController.dashboard()`
  - `TaskService.getTopPendingTasks()`
  - `TaskService.getAllTasks()`
  - `TaskMapper`로 `TaskView` 변환
- `POST /tasks`:
  - `TaskCreateRequest` 검증
  - `TaskService.createTask()`
- `POST /tasks/{taskId}/complete`:
  - `TaskService.markDone()`
  - 미존재 시 `TaskNotFoundException`
  - `GlobalExceptionHandler`에서 리다이렉트 처리

## 작업 원칙

- 기능 변경 없이 작은 단계로 수정한다.
- 외부 API 호출, 네트워크 접근, DB 접속/조회/변경, 파일 삭제, 의존성 추가, 대규모 파일 이동은 먼저 사용자 확인이 필요하다.
- secret, token, password, key, 환경변수 값을 읽거나 출력하지 않는다.
- DB 변경 작업인 `DELETE`, `TRUNCATE`, `DROP`, `UPDATE`는 테스트 목적이라도 수행하지 않는다.
- 기존 사용자 변경사항은 되돌리지 않는다.

## 테스트 원칙

- 서비스는 단위 테스트를 우선한다.
- 웹 계층은 `@WebMvcTest`로 컨트롤러 흐름을 검증한다.
- 저장소 테스트는 실제 필요가 생길 때만 추가한다.

## 검증 상태

다음 명령이 현재 작업 상태에서 성공했다.

```bash
GRADLE_USER_HOME=.gradle-home ./gradlew test --no-daemon
GRADLE_USER_HOME=.gradle-home ./gradlew build --no-daemon
```

## 다음 후보 작업

- `TaskRepository` 슬라이스 테스트 추가
- 화면 메시지 정책 세분화
- 시딩 on/off를 profile 기반으로 분리
- 향후 도메인 추가 시 `task`와 동일한 도메인 하위 계층 구조 유지
