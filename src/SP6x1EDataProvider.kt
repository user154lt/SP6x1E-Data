import java.awt.Color
import java.util.Calendar
import java.util.UUID
import kotlin.code
import kotlin.collections.plus
import kotlin.collections.toByteArray
import kotlin.ranges.coerceIn
import kotlin.text.forEach
import kotlin.text.substring

enum class PowerStatus{
    ON,
    OFF;

    fun toByte() =
        if(this == ON) 0x01.toByte() else 0x00.toByte()
}

enum class TimingSetStatus{
    SET,
    CLEAR;

    fun toByte() =
        if(this == SET) 0x01.toByte() else 0x00.toByte()
}

enum class PixelOrder{
    RGB,
    RBG,
    GRB,
    GBR,
    BRG,
    BGR;

    fun toByte() =
        this.ordinal.toByte()
}

/**
 * Provides data for SP621E and SP611E lights, mic data is only applicable to SP611E lights
 */
class SP6x1EDataProvider {

    val serviceUUID = UUID.fromString("0000ffe0-0000-1000-8000-00805f9b34fb")
    val characteristicUUID = UUID.fromString("0000ffe1-0000-1000-8000-00805f9b34fb")

    /**
     * Makes characteristic values for turning the lights on/off
     * @param powerStatus Enum value for ON/OFF
     */
    fun makePowerData(powerStatus: PowerStatus) =
        byteArrayOf(
            0xA0.toByte(),
            0x62.toByte(),
            0x01.toByte(),
            powerStatus.toByte(),
        )

    /**
     * Makes characteristic values to set the color of the lights. The final byte can also
     * be used to set the brightness at the same time as setting the color, but to keep things
     * clear I have simply used the value 0xFF (max brightness) here. The values for the brightness are in the same
     * range as the function for creating brightness data (1..255). Please note that if the lights are in pattern
     * or microphone mode then you must end that mode before writing color data by writing the pattern data with
     * index 190 (0xBE)
     * @param color The RGB color that you wish to set.
     */
    fun makeColorData(color: Color) =
        byteArrayOf(
            0xA0.toByte(),
            0x69.toByte(),
            0x04.toByte(),
            color.red.toByte(),
            color.green.toByte(),
            color.blue.toByte(),
            0xFF.toByte()
        )

    /**
     * Makes characteristic values to set the pattern of the lights, this data can also be used to set the mic eq/mode
     * if you pass one of the valid mic mode indices. You must end this mode before setting a single color by writing
     * the data with index 190 (0xBE)
     * @param pattern Pattern to set, values are in range 1..142
     * @see PatternListProvider
     */
    fun makePatternData(pattern: Pattern) =
        byteArrayOf(
            0xA0.toByte(),
            0x63.toByte(),
            0x01.toByte(),
            pattern.index.coerceIn(1..142).toByte(),
        )

    /**
     * Makes characteristic values to set the speed of the pattern
     * @param speed Speed to set, values are in range 1..10
     */
    fun makeSpeedData(speed: Int) =
        byteArrayOf(
            0xA0.toByte(),
            0x67.toByte(),
            0x01.toByte(),
            speed.coerceIn(1..10).toByte(),
        )

    /**
     * Makes characteristic values to the length of the pattern effect (How much of the strip each cycle of
     * the pattern takes up)
     * @param length Length to set, values are in range 1..150
     */
    fun makeEffectLengthData(length: Int) =
        byteArrayOf(
            0xA0.toByte(),
            0x68.toByte(),
            0x01.toByte(),
            length.coerceIn(1..150).toByte(),
        )

    /**
     * Makes characteristic values to set the brightness of the lights
     * @param brightness Brightness to set, values are in range 1..255
     */
    fun makeBrightnessData(brightness: Int) =
        byteArrayOf(
            0xA0.toByte(),
            0x66.toByte(),
            0x01.toByte(),
            brightness.coerceIn(1..255).toByte(),
        )


    /**
     * Makes characteristic values to set the mic eq/mode, this data can also be used to set the pattern if you pass
     * one of the valid pattern indices. You must end this mode before setting a single color by writing the data with
     * index 190 (0xBE)
     * @param mode Mode/eq to set, values are in range 201..218, 190 turns off.
     * @see MicModeProvider
     */
    fun makeMicEqData(mode: Pattern) =
        byteArrayOf(
            0xA0.toByte(),
            0x63.toByte(),
            0x01.toByte(),
            mode.index.toByte(),
        )

    /**
     * Makes characteristic values to set the sensitivity of the mic
     * @param sensitivity Sensitivity to set, values are in range 1..16
     */
    fun makeMicSensitivityData(sensitivity: Int) =
        byteArrayOf(
            0xA0.toByte(),
            0x6B.toByte(),
            0x01.toByte(),
            sensitivity.coerceIn(1..16).toByte()
        )


    /**
     * Makes characteristic values to set on/off timings for the lights
     * @param timing Data class to wrap timing data, however all times are handled as seconds past midnight
     * @param timingSetStatus Enum to represent whether timing should be set or cleared, values are SET/CLEAR
     * @see Timing
     */
    fun makeTimingData(timing: Timing, timingSetStatus: TimingSetStatus): ByteArray{
        val calendar = Calendar.getInstance()
        val currentSecsBytes = Timing(
            hour = calendar.get(Calendar.HOUR_OF_DAY),
            minute = calendar.get(Calendar.MINUTE),
            second = calendar.get(Calendar.SECOND)
        ).secondOfDayBytes()
        val currentDay = timingDayFrom(calendar)
        val timingSecsBytes = timing.secondOfDayBytes()
        return byteArrayOf(
            0xA0.toByte(),
            0x6E.toByte(),
            0x0C.toByte(),
            currentSecsBytes[0],
            currentSecsBytes[1],
            currentSecsBytes[2],
            currentDay.toByte(),
            0x00.toByte(),
            0x00.toByte(),
            timingSetStatus.toByte(),
            timingSecsBytes[0],
            timingSecsBytes[1],
            timingSecsBytes[2],
            timing.powerStatus.toByte(),
            timing.weekdaysByte()
        )
    }

    /**
     * Makes Int values to represent a day of the week for the timing function. The week starts on Monday, whose
     * value is 0
     */
    private fun timingDayFrom(calendar: Calendar) =
        if(calendar.get(Calendar.DAY_OF_WEEK) == 1) 6 else calendar.get(Calendar.DAY_OF_WEEK) - 2


    /**
     * Makes characteristic values to set the color ordering of each pixel
     * @param pixelOrder Enum containing all possible orderings
     */
    fun makePixelOrderData(pixelOrder: PixelOrder) =
        byteArrayOf(
            0xA0.toByte(),
            0x64.toByte(),
            0x01.toByte(),
            pixelOrder.toByte()
        )


    /**
     * Makes characteristic values to rename the controller
     * @param name The new name for the controller, maximum length is 10 characters
     */
    fun makeControllerRenameData(name: String): ByteArray{
        val truncatedString = name.substring(Integer.min(name.length, 10))
        val charBytes = mutableListOf<Byte>()
        truncatedString.forEach {
            charBytes.add(it.code.toByte())
        }
        return byteArrayOf(0xA0.toByte(), 0x61.toByte(), charBytes.size.toByte()) + charBytes.toByteArray()
    }
}