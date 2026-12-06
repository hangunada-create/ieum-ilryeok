# 괜찮아 일력 2027 — 안드로이드 위젯

이상한 생선가게 이음수산이 만든 2027년 일력이에요. 날마다 쌩쌩·생강·선도님·치즈와 네오가 돌아가며 "괜찮다"고 말해 줘요. 365장이 앱 안에 들어 있어서 인터넷 없이도 날마다 바뀌어요.

## 설치

1. **[앱 파일 내려받기 (ieum-ilryeok.apk)](https://github.com/hangunada-create/ieum-ilryeok/releases/latest/download/ieum-ilryeok.apk)**
2. 내려받은 파일을 눌러 설치해요. 처음이면 휴대폰이 "출처를 알 수 없는 앱 설치"를 물어요. **설정 → 이 출처 허용**을 켜고 다시 설치를 눌러요.
3. '괜찮아 일력' 앱을 열고 **홈 화면에 위젯 놓기**를 눌러요. 끝!

단추가 안 되는 휴대폰이면: 홈 화면 빈 곳을 길게 누르기 → 위젯 → '괜찮아 일력'을 길게 눌러 놓기.

아이폰은 [설치 안내 페이지](https://claude.ai/artifact/X7XrK4rssMx92N7j2EvyaJ)의 Scriptable 방법을 써 주세요.

## 마음대로 써도 돼요

이 일력의 문장과 코드는 자유롭게 가져다 고치고 퍼뜨려도 좋아요. 이음수산은 만든 것이 복제되어 퍼지기를 바라요.

make life yummy · we are all connected · [ieumfish.co.kr](https://ieumfish.co.kr)

## 만드는 사람용

- `app/src/main/assets/days.json` — 365장 `[화자, 공휴일, 한 마디]`
- `main`에 올리면 GitHub Actions가 앱 파일을 만들어 위 내려받기 링크를 새로 바꿔요.
