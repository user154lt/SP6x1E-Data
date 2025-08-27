import kotlin.collections.forEachIndexed

fun Timing.weekdaysByte(): Byte{
    var packed = 0
    this.weekdays.forEachIndexed { index, weekday ->
        if(weekday) packed = packed or (1 shl index)
    }
    return packed.toByte()
}

fun Timing.secondOfDayBytes(): ByteArray {
    val seconds = (this.hour * 3600) + (this.minute * 60) + this.second
    return byteArrayOf(
        ((seconds and 0xFF0000) shr 16).toByte(),
        ((seconds and 0xFF00) shr 8).toByte(),
        (seconds and 0xFF).toByte()
    )
}

data class Timing(
    val powerStatus: PowerStatus = PowerStatus.ON,
    val hour: Int = 0,
    val minute: Int = 0,
    val second: Int = 0,
    val weekdays: List<Boolean> = List(7) { it -> false }
)