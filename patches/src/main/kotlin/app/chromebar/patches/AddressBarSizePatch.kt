package app.chromebar.patches

import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption

/** Tên dimen ở các bản Chrome còn giữ tên tài nguyên (bản chính thức thường đã bị ẩn tên). */
private val TARGET_DIMENS = listOf(
    "toolbar_height_no_shadow",
    "toolbar_height",
    "toolbar_url_bar_height",
)

@Suppress("unused")
val addressBarSizePatch = resourcePatch(
    name = "Kích thước thanh địa chỉ",
    description = "Chỉnh chiều cao thanh địa chỉ Chrome.",
) {
    compatibleWith(CHROME)

    val heightDp by intOption(
        key = "heightDp",
        default = 48,
        title = "Chiều cao (dp)",
        description = "Chiều cao thanh địa chỉ. Chrome mặc định khoảng 56dp.",
        required = true,
    )
    val dimenIds by stringOption(
        key = "dimenIds",
        title = "Tên/ID dimen cần sửa (tuỳ chọn)",
        description = "Ngăn cách bằng dấu phẩy, ví dụ 0x7f080123. Để trống = tự dò.",
    )
    val fallbackByValue by booleanOption(
        key = "fallbackByValue",
        default = true,
        title = "Tự dò theo giá trị khi tên bị ẩn",
        description = "Chrome chính thức xoá tên tài nguyên. Bật: sửa các dimen có giá trị đúng bằng chiều cao gốc bên dưới.",
        required = true,
    )
    val sourceDp by intOption(
        key = "sourceDp",
        default = 56,
        title = "Chiều cao gốc cần dò (dp)",
        description = "Chiều cao thanh công cụ mặc định của Chrome (thường 56).",
        required = true,
    )

    execute {
        val newValue = "${heightDp ?: 48}dp"
        document("res/values/dimens.xml").use { doc ->
            val custom = parseIdList(dimenIds)
            var count = doc.setValues("dimen", custom.ifEmpty { TARGET_DIMENS }, newValue)
            if (count == 0 && custom.isEmpty() && fallbackByValue != false) {
                count = doc.setValuesByDp("dimen", sourceDp ?: 56, newValue)
            }
            requireMatched(count, "dimen chiều cao", "dimens.xml", doc)
        }
    }
}
