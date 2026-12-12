# Локальные шрифты

В проект включены Inter Regular и Inter SemiBold в формате OTF.
Семейство опубликовано в Google Fonts: https://fonts.google.com/specimen/Inter
Исходный проект: https://github.com/rsms/inter

В этой среде использованы доступные локальные копии семейства из комплекта
Android Studio. В ходе работы шрифты с Google Fonts повторно не скачивались.
Лицензия SIL Open Font License 1.1 находится в `LICENSES/Inter-OFL.txt`.

Шрифты находятся в `app/src/main/res/font`, поэтому приложение не загружает
их по сети. Для проверки нужного начертания в Android Studio откройте Type.kt.
