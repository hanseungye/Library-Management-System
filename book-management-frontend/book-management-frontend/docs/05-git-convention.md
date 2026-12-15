# 05. Git 컨벤션

> 목표: **main은 항상 실행되는 상태**로 유지하고, 각자 작업은 브랜치에서 → PR로 합친다.

---

## 1. 브랜치

### 구조
```
main  ← 항상 실행되는 상태. 직접 push 금지, PR로만 합침
 ├── feat/book-list-view
 ├── feat/book-detail-delete
 └── fix/header-link
```

### 이름 규칙: `종류/페이지-기능`
| 종류 | 언제 | 예 |
|---|---|---|
| `feat/` | 새 기능 | `feat/book-detail-view` |
| `fix/` | 버그 수정 | `fix/book-list-empty-state` |
| `style/` | CSS·디자인만 | `style/book-card-layout` |
| `docs/` | 문서·README | `docs/readme-run-guide` |
| `refactor/` | 동작 같고 코드 정리 | `refactor/book-form-validation` |
| `chore/` | 설정·패키지 | `chore/eslint-rule` |

- 소문자 + 하이픈(`-`)만. **한글·공백·대문자·사람 이름 X**
- **브랜치 하나 = 기능 하나.** 끝나면 PR → 머지 → 새 브랜치
- **하루에 한 번 이상 PR** (3일 내내 브랜치 하나 쓰지 않기)

---

## 2. 커밋 메시지

### 형식: `종류: 무엇을 했는지` (한국어 OK)
```
feat: 도서 상세 조회 연동
fix: 삭제 후 목록으로 이동하지 않는 문제 수정
style: 도서 카드 여백 조정
docs: README 실행 방법 추가
refactor: 폼 유효성 검사를 validate.js로 분리
chore: json-server 스크립트 추가
```

| 좋은 커밋 | 나쁜 커밋 |
|---|---|
| `feat: 도서 삭제 확인창 추가` | `수정` / `ㅇㅇ` / `final` / `진짜최종` |
| 한 커밋 = 한 가지 변경 | 하루 작업 전부를 커밋 하나로 |

---

## 3. 하루 작업 흐름

### 작업 시작
```bash
git checkout main
git pull origin main                     # 최신 main 받기
git checkout -b feat/book-detail-view    # 새 브랜치
```

### 작업 중 (기능 단위로 자주)
```bash
git status                               # 무엇이 바뀌었는지 먼저 확인!
git restore db.json                      # ⚠ 테스트 데이터 변경은 되돌리기 (4절)
git add src/pages/BookDetail.jsx src/pages/BookDetail.css
git commit -m "feat: 도서 상세 조회 연동"
```

### 기능 완료 → PR
```bash
git push -u origin feat/book-detail-view
```
→ GitHub에서 **Compare & pull request** → 양식 작성 → 리뷰어 1명 지정

### 다른 사람 작업이 main에 머지되면
```bash
git checkout main
git pull origin main
git checkout feat/book-detail-view       # 내 브랜치로 돌아와서
git merge main                           # 최신 main 반영
```

---

## 4. ⚠ db.json 주의 (가장 흔한 충돌 원인)

json-server는 **등록·수정·삭제를 테스트할 때마다 db.json을 직접 바꾼다.**
그대로 커밋하면 5명의 테스트 데이터가 서로 충돌하고, AI 표지(Data URL)가 들어가면 파일이 수 MB가 된다.

- **커밋 전에 항상 `git restore db.json`** 으로 원래대로 되돌린다
- db.json의 **필드 구조나 예시 데이터를 바꿔야 할 때만** 따로 `chore/` 브랜치로 PR
- `git add .` 대신 **바꾼 파일만 골라서 add** 하는 습관

---

## 5. Pull Request 규칙

| 항목 | 규칙 |
|---|---|
| 제목 | 커밋과 같은 형식 — `feat: 도서 상세 조회 연동` |
| 본문 | PR 양식(무엇을 / 왜 / 확인 방법 / 스크린샷) 채우기 |
| 크기 | 작게. 파일 10개 넘으면 나눌 수 있는지 먼저 생각 |
| 리뷰 | **본인 제외 1명 확인 후 머지** |
| 머지 | 리뷰 받은 **작성자가 직접** Merge → **Delete branch** 클릭 |
| 리뷰어가 볼 것 | ① 실행되는가 ② `fetch`를 페이지에서 직접 부르지 않는가 ③ 개발 가이드 규격(props·함수 이름)을 지켰는가 ④ `console.log`·`.env`·API Key 없는가 |

### 리뷰 코멘트 말투
- "이건 왜 이렇게 했어?" 대신 → **"여기 이렇게 하면 어떨까요? (이유)"**
- 칭찬도 남기기: "이 부분 깔끔하네요 👍"
- 질문은 언제든 OK — **모르는 걸 묻는 게 팀 속도를 올린다**

---

## 6. 공통 파일은 수정 전에 단톡 공지

아래 파일은 모두가 쓰므로 **수정 전에 먼저 알리고**, 수정 PR은 빨리 머지한다.

```
src/App.jsx                 src/services/bookApi.js
src/components/*            src/styles/global.css
package.json                db.json
```

남의 담당 파일은 직접 고치지 않고 담당자에게 요청한다.

---

## 7. 절대 하지 않기

| 금지 | 이유 |
|---|---|
| `git push origin main` | main이 깨지면 모두가 멈춤 |
| `git push --force` | 다른 사람 커밋이 사라질 수 있음 |
| `.env`, API Key 커밋 | 한 번 올라가면 기록에 영구히 남음 |
| `node_modules` 커밋 | 수백 MB, `.gitignore`로 막혀 있음 |
| 확인 없이 `git add .` | db.json·불필요한 파일이 섞여 들어감 |

---

## 8. 문제가 생기면

| 상황 | 해결 |
|---|---|
| **main에서 실수로 커밋함** (아직 push 전) | **push하지 말고** 조장에게 바로 알리기 |
| 충돌(conflict) 발생 | VS Code에서 충돌 파일 열기 → `Accept Current / Incoming / Both` 중 선택 → 저장 → `git add` → `git commit`. **남의 코드 부분이면 담당자와 같이 결정** |
| push가 `rejected` | `git pull origin <내 브랜치>` 후 다시 push |
| `Permission denied` / `403` | 조직 초대 수락했는지 확인 → 조장에게 문의 |
| 뭐가 뭔지 모르겠음 | `git status` 결과를 캡처해서 단톡에 공유 |
