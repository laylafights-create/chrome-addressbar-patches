package app.chromebar.patches

import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption

// TODO: xác nhận các tên này bằng tools/tim-tai-nguyen.sh với đúng bản Chrome của bạn.
private val CORNER_DIMENS = listOf("location_bar_corner_radius", "omnibox_corner_radius")
private val PADDING_DIMENS = listOf("location_bar_vertical_margin", "toolbar_edge_padding")
private val BAR_COLORS = listOf("omnibox_background_color", "location_bar_background_color")
private val TOOLBAR_COLORS = listOf("toolbar_background_color", "default_bg_color_elev_2")

/**
 * Giao diện thanh địa chỉ: bo góc, khoảng đệm, màu nền ô nhập, màu nền thanh công cụ.
 * Mọi tuỳ chọn để trống = giữ nguyên mặc định của Chrome.
 */
@Suppress("unused")
val addressBarAppearancePatch = resourcePatch(
    name = "Giao diện thanh địa chỉ",
    description = "Bo góc, khoảng đệm và màu sắc của thanh địa chỉ. Để trống = giữ mặc định.",
) {
    compatibleWith(CHROME)

    val cornerDp by intOption(
        key = "cornerDp",
        title = "Độ bo góc (dp)",
        description = "0 = vuông, 24 = bo tròn nhiều. Để trống để giữ mặc định.",
    )
    val paddingDp by intOption(
        key = "paddingDp",
        title = "Khoảng đệm dọc (dp)",
        description = "Khoảng cách trên/dưới của ô nhập địa chỉ.",
    )
    val barColor by stringOption(
        key = "barColor",
        title = "Màu ô nhập địa chỉ (chế độ sáng)",
        description = "Dạng #RRGGBB hoặc #AARRGGBB, ví dụ #E8F0FE.",
    )
    val barColorDark by stringOption(
        key = "barColorDark",
        title = "Màu ô nhập địa chỉ (chế độ tối)",
        description = "Dạng #RRGGBB hoặc #AARRGGBB, ví dụ #2B2D31.",
    )
    val toolbarColor by stringOption(
        key = "toolbarColor",
        title = "Màu nền thanh công cụ (chế độ sáng)",
        description = "Dạng #RRGGBB hoặc #AARRGGBB.",
    )
    val toolbarColorDark by stringOption(
        key = "toolbarColorDark",
        title = "Màu nền thanh công cụ (chế độ tối)",
        description = "Dạng #RRGGBB hoặc #AARRGGBB.",
    )

    // Chrome chính thức xoá tên tài nguyên: nhập ID (vd 0x7f080123) để chỉ rõ tài nguyên cần sửa.
    val cornerIds by stringOption(
        key = "cornerIds",
        title = "Tên/ID dimen bo góc (tuỳ chọn)",
        description = "Ngăn cách bằng dấu phẩy. Để trống = dùng tên mặc định.",
    )
    val paddingIds by stringOption(
        key = "paddingIds",
        title = "Tên/ID dimen khoảng đệm (tuỳ chọn)",
        description = "Ngăn cách bằng dấu phẩy. Để trống = dùng tên mặc định.",
    )
    val barColorIds by stringOption(
        key = "barColorIds",
        title = "Tên/ID màu ô nhập (tuỳ chọn)",
        description = "Ngăn cách bằng dấu phẩy. Để trống = dùng tên mặc định.",
    )
    val toolbarColorIds by stringOption(
        key = "toolbarColorIds",
        title = "Tên/ID màu thanh công cụ (tuỳ chọn)",
        description = "Ngăn cách bằng dấu phẩy. Để trống = dùng tên mặc định.",
    )

    execute {
        cornerDp?.let { v ->
            document("res/values/dimens.xml").use {
                requireMatched(it.setValues("dimen", parseIdList(cornerIds).ifEmpty { CORNER_DIMENS }, "${v}dp"), "dimen bo góc", "dimens.xml", it)
            }
        }
        paddingDp?.let { v ->
            document("res/values/dimens.xml").use {
                requireMatched(it.setValues("dimen", parseIdList(paddingIds).ifEmpty { PADDING_DIMENS }, "${v}dp"), "dimen khoảng đệm", "dimens.xml", it)
            }
        }

        fun colors(path: String, bar: String?, toolbar: String?) {
            if (bar == null && toolbar == null) return
            document(path).use { doc ->
                bar?.let { requireMatched(doc.setValues("color", parseIdList(barColorIds).ifEmpty { BAR_COLORS }, it.asColorOrThrow()), "màu ô nhập", path, doc, "color") }
                toolbar?.let { requireMatched(doc.setValues("color", parseIdList(toolbarColorIds).ifEmpty { TOOLBAR_COLORS }, it.asColorOrThrow()), "màu thanh công cụ", path, doc, "color") }
            }
        }
        colors("res/values/colors.xml", barColor, toolbarColor)
        colors("res/values-night/colors.xml", barColorDark, toolbarColorDark)
    }
}
