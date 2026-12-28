#!/bin/bash
# بيجهز مفتاح التوقيع من أسرار المستودع، وبيستحمل غلطات اللصق. مبيطبعش أي قيمة سرية.
A="$KS"$'\n'"$PW"
B=$(printf '%s' "$A" | tr -d '\r' | grep -oE '[A-Za-z0-9+/]{1000,}={0,2}' | head -1)
[ -z "$B" ] && B=$(printf '%s' "$KS" | tr -cd 'A-Za-z0-9+/=')
P=$(printf '%s' "$A" | tr -d '\r' | grep -oE '(^|[^A-Za-z0-9+/])[0-9a-f]{24}($|[^A-Za-z0-9+/=])' | grep -oE '[0-9a-f]{24}' | head -1)
[ -z "$P" ] && P=$(printf '%s' "$PW" | tr -d ' \r\n')
[ -n "$P" ] && echo "::add-mask::$P"
echo "طول القيمة الأولى: ${#KS} (المفروض 3508)، والتانية: ${#PW} (المفروض 24)"
printf '%s' "$B" | base64 -d > "$1" 2>/dev/null
if ! keytool -list -keystore "$1" -storepass:env P -alias kashf >/dev/null 2>&1 && ! P="$P" keytool -list -keystore "$1" -storepass:env P -alias kashf >/dev/null 2>&1; then
  if [ "$(printf '%s' "$B" | wc -c)" -ne 3508 ]; then echo "::error::ANDROID_KEYSTORE_B64 ناقص أو غلط (وصل منه ${#B} حرف من 3508)"; else echo "::error::ANDROID_KEYSTORE_PASS غلط أو مش موجود"; fi
  exit 1
fi
echo "KEYSTORE_PASS=$P" >> "$GITHUB_ENV"; echo "المفتاح سليم"
