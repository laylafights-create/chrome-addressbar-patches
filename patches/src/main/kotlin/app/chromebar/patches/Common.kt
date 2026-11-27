package app.chromebar.patches

import app.morphe.patcher.patch.PatchException
import org.w3c.dom.Document
import org.w3c.dom.Element

const val CHROME = "com.android.chrome"

/** Chrome (bản chính thức) xoá tên tài nguyên → trình giải mã đặt tên giả, ví dụ `dimen_0x7f080123`. */
private val RES_ID = Regex("0x7f[0-9a-fA-F]{6}")

private fun String.resId(): String? = RES_ID.find(this)?.value?.lowercase()

private fun Document.elements(tag: String): List<Element> {
    val nodes = getElementsByTagName(tag)
    return (0 until nodes.length).map { nodes.item(it) as Element }
}

/** Tách danh sách người dùng nhập (phẩy, chấm phẩy, xuống dòng, khoảng trắng). */
fun parseIdList(s: String?): List<String> =
    s.orEmpty().split(',', ';', '\n', ' ').map { it.trim() }.filter { it.isNotEmpty() }

/**
 * Đặt giá trị cho các thẻ <tag name="..."> khớp [keys].
 * Mỗi phần tử của [keys] có thể là tên tài nguyên (toolbar_height) hoặc ID (0x7f080123 / dimen_0x7f080123).
 * Trả về số thẻ đã sửa.
 */
fun Document.setValues(tag: String, keys: Collection<String>, value: String): Int {
    val ids = keys.mapNotNull { it.resId() }.toSet()
    var count = 0
    for (el in elements(tag)) {
        val name = el.getAttribute("name")
        if (name in keys || name.resId()?.let { it in ids } == true) {
            el.textContent = value
            count++
        }
    }
    return count
}

/**
 * Dự phòng khi tên bị ẩn: sửa mọi <tag> có giá trị đúng bằng [fromDp] dp (vd 56.0dip).
 * Chỉ dùng khi không khớp được theo tên/ID.
 */
fun Document.setValuesByDp(tag: String, fromDp: Int, value: String): Int {
    val re = Regex("^$fromDp(\\.0+)?\\s*(dip|dp)$")
    var count = 0
    for (el in elements(tag)) {
        if (re.matches(el.textContent.trim())) {
            el.textContent = value
            count++
        }
    }
    return count
}

/** True nếu hầu hết tên tài nguyên đã bị ẩn (dạng dimen_0x7f...). */
fun Document.namesStripped(tag: String): Boolean {
    val all = elements(tag)
    return all.isNotEmpty() && all.count { it.getAttribute("name").resId() != null } * 2 > all.size
}

/** Liệt kê dữ liệu chẩn đoán khi không khớp (xuất hiện trong log lỗi của Morphe Manager). */
fun Document.describe(tag: String): String {
    val all = elements(tag)
    if (namesStripped(tag)) {
        // Tên đã bị ẩn: gom theo giá trị để người dùng chọn ID.
        val top = all.groupBy { it.textContent.trim() }
            .entries.sortedByDescending { it.value.size }.take(8)
            .joinToString("; ") { (v, els) ->
                "$v ×${els.size} [" + els.take(4).joinToString(",") { it.getAttribute("name").resId() ?: "?" } + "]"
            }
        return "Tổng <$tag>: ${all.size}. Tên tài nguyên đã bị ẩn trong APK này. Giá trị phổ biến: $top"
    }
    val kw = Regex("toolbar|omnibox|location|url|bar|height", RegexOption.IGNORE_CASE)
    val hits = all.filter { kw.containsMatchIn(it.getAttribute("name")) }
        .take(60).joinToString("; ") { "${it.getAttribute("name")}=${it.textContent}" }
    return "Tổng <$tag>: ${all.size}. Khớp từ khoá: [$hits]"
}

/** Báo lỗi rõ ràng khi không khớp tên tài nguyên nào, kèm dữ liệu chẩn đoán. */
fun requireMatched(count: Int, what: String, file: String, doc: Document? = null, tag: String = "dimen") {
    if (count == 0) {
        throw PatchException(
            "Không tìm thấy $what trong $file." +
                (doc?.let { " " + it.describe(tag) } ?: "") +
                " Có thể nhập tên/ID tài nguyên thủ công trong tuỳ chọn của patch."
        )
    }
}

/** Kiểm tra màu dạng #RRGGBB hoặc #AARRGGBB. */
fun String.asColorOrThrow(): String {
    val s = trim()
    if (!Regex("^#([0-9a-fA-F]{6}|[0-9a-fA-F]{8})$").matches(s)) {
        throw PatchException("Màu \"$this\" không hợp lệ. Dùng dạng #RRGGBB hoặc #AARRGGBB.")
    }
    return s
}
