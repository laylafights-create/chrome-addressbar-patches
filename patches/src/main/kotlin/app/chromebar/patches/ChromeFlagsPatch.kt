package app.chromebar.patches

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.stringOption

/**
 * Hàm Chrome dùng để kiểm tra feature flag, dạng ChromeFeatureList.isEnabled(String): boolean.
 * TODO (bắt buộc): xác nhận bằng jadx. Nếu là hàm instance thì đổi FLAG_NAME_REGISTER thành "p1".
 */
private val isFeatureEnabledFingerprint = Fingerprint(
    returnType = "Z",
    parameters = listOf("Ljava/lang/String;"),
    strings = listOf("Unknown feature"), // TODO: xác nhận chuỗi lỗi thực tế trong bản Chrome của bạn
)
private const val FLAG_NAME_REGISTER = "p0"

private fun parse(s: String?) =
    s.orEmpty().split(',', '\n', ';').map { it.trim() }.filter { it.isNotEmpty() }
        .onEach { require(Regex("^[A-Za-z0-9_.]+$").matches(it)) { "Tên flag không hợp lệ: $it" } }

/**
 * Bật/tắt feature flag của Chrome theo tên (xem tên ở chrome://flags hoặc chrome://version).
 * Dùng để bật/tắt nút Lens, giọng nói, thanh địa chỉ dưới, v.v. mà không cần biết method từng nút.
 */
@Suppress("unused")
val chromeFlagsPatch = bytecodePatch(
    name = "Bật/tắt Feature Flag",
    description = "THỬ NGHIỆM: ép bật/tắt feature flag theo tên. Cần fingerprint khớp đúng bản Chrome, nếu không sẽ báo lỗi. Để trống cả hai ô = không làm gì.",
) {
    compatibleWith(CHROME)

    val enable by stringOption(
        key = "enableFlags",
        title = "Flag cần BẬT",
        description = "Danh sách tên flag, ngăn cách bằng dấu phẩy.",
    )
    val disable by stringOption(
        key = "disableFlags",
        title = "Flag cần TẮT",
        description = "Danh sách tên flag, ngăn cách bằng dấu phẩy.",
    )

    execute {
        val on = parse(enable)
        val off = parse(disable)
        if (on.isEmpty() && off.isEmpty()) return@execute

        val smali = buildString {
            (off.map { it to 0 } + on.map { it to 1 }).forEachIndexed { i, (name, value) ->
                appendLine(
                    """
                    const-string v0, "$name"
                    invoke-virtual {$FLAG_NAME_REGISTER, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                    move-result v0
                    if-eqz v0, :next_$i
                    const/4 v0, 0x$value
                    return v0
                    :next_$i
                    """.trimIndent()
                )
            }
        }
        isFeatureEnabledFingerprint.method.addInstructionsWithLabels(0, smali)
    }
}
