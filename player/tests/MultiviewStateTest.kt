import com.ekofire4.unifiedmediatv.playerui.*

fun main() {
    val single = MultiSession.start("a", 4, 2)
    check(single.channels == listOf("a"))
    val dual = single.add("b")
    check(dual.channels == listOf("a", "b"))
    check(dual.add("c").channels == dual.channels)
    check(dual.add("a").channels == dual.channels)
    check(dual.add("").channels == dual.channels)
    val audible = dual.selectAudio(1)
    check(audible.audioIndex == 1)
    check(audible.remove("a").audioIndex == 0)
    check(audible.expand("b").channels == listOf("b"))
    check(MultiSession.start("a", 1, 4).add("b").channels.size == 1)
    println("Multiview state regression tests passed")
}
