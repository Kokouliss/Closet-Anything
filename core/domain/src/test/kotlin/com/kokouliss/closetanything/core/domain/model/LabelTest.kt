package com.kokouliss.closetanything.core.domain.model

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class LabelTest {

    @Test
    fun aLabelSurvivesTheTripThroughItsLink() {
        val space = Label("hAbc123", "sXyz789")
        val box = Label("hAbc123", "sXyz789", "bQrs456")
        assertThat(space.toLink()).isEqualTo("closetanything://l/1/hAbc123/sXyz789")
        assertThat(Label.fromLink(space.toLink())).isEqualTo(space)
        assertThat(Label.fromLink(" " + box.toLink() + "\n")).isEqualTo(box)
    }

    @Test
    fun anythingElseIsNotALabel() {
        assertThat(Label.fromLink("https://example.com")).isNull()
        assertThat(Label.fromLink("closetanything://l/2/h/s")).isNull()
        assertThat(Label.fromLink("closetanything://l/1/h")).isNull()
        assertThat(Label.fromLink("closetanything://l/1/h/s/b/extra")).isNull()
        assertThat(Label.fromLink("closetanything://l/1/h/../s")).isNull()
        assertThat(Label.fromLink("closetanything://l/1/h/s?x=1")).isNull()
    }

    @Test
    fun aLinkFromOutsideIsAnInviteALabelOrNothing() {
        assertThat(Arrival.from(InviteCode.link("ABCD2345"))).isEqualTo(Arrival.Invite("ABCD2345"))
        assertThat(Arrival.from("closetanything://l/1/h/s")).isEqualTo(Arrival.Scanned(Label("h", "s")))
        assertThat(Arrival.from("https://closet-anything.web.app/other")).isNull()
    }
}
