#!/usr/bin/env bash
# Dùng: apktool d chrome.apk -o chrome_src && tools/tim-tai-nguyen.sh chrome_src
# Chrome chính thức thường xoá tên tài nguyên (name="APKTOOL_DUMMYVAL_0x7f..."/"dimen_0x7f...").
# Khi đó tìm theo giá trị: các dimen 56dp là ứng viên chiều cao thanh công cụ.
d="${1:?Cần thư mục apktool}"
f="$d/res/values/dimens.xml"
echo "== dimen 56dp (ứng viên chiều cao toolbar)"
grep -oE '<dimen name="[^"]*"[^>]*>56(\.0)?(dip|dp)<' "$f" | sort -u
echo "== dimen theo từ khoá (chỉ hữu ích khi tên còn nguyên)"
for p in toolbar omnibox location_bar url_bar; do
  echo "-- $p"; grep -rhoE "<dimen name=\"[^\"]*$p[^\"]*\"[^<]*" "$d"/res/values*/dimens.xml | sort -u
  grep -rhoE "<color name=\"[^\"]*$p[^\"]*\"[^<]*" "$d"/res/values*/colors.xml | sort -u
done
