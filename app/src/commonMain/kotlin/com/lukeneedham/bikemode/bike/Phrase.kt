package com.lukeneedham.bikemode.bike

import com.lukeneedham.bikemode.generated.resources.Res
import com.lukeneedham.bikemode.generated.resources.speak_after_preview
import com.lukeneedham.bikemode.generated.resources.speak_cancelled
import com.lukeneedham.bikemode.generated.resources.speak_confirm_help
import com.lukeneedham.bikemode.generated.resources.speak_llm_failed
import com.lukeneedham.bikemode.generated.resources.speak_llm_not_configured
import com.lukeneedham.bikemode.generated.resources.speak_message_recorded
import com.lukeneedham.bikemode.generated.resources.speak_message_too_short
import com.lukeneedham.bikemode.generated.resources.speak_navigating
import com.lukeneedham.bikemode.generated.resources.speak_navigation_failed
import com.lukeneedham.bikemode.generated.resources.speak_no_music_player
import com.lukeneedham.bikemode.generated.resources.speak_not_understood
import com.lukeneedham.bikemode.generated.resources.speak_record_failed
import com.lukeneedham.bikemode.generated.resources.speak_recording_for
import com.lukeneedham.bikemode.generated.resources.speak_send_failed
import com.lukeneedham.bikemode.generated.resources.speak_sending
import com.lukeneedham.bikemode.generated.resources.speak_sent
import org.jetbrains.compose.resources.StringResource

/** Everything Bike Mode says by itself. The text is in the string resources. */
enum class Phrase(val resource: StringResource) {
    NotUnderstood(Res.string.speak_not_understood),
    RecordFailed(Res.string.speak_record_failed),
    RecordingFor(Res.string.speak_recording_for),
    MessageTooShort(Res.string.speak_message_too_short),
    MessageRecorded(Res.string.speak_message_recorded),
    AfterPreview(Res.string.speak_after_preview),
    ConfirmHelp(Res.string.speak_confirm_help),
    Sending(Res.string.speak_sending),
    Sent(Res.string.speak_sent),
    SendFailed(Res.string.speak_send_failed),
    Cancelled(Res.string.speak_cancelled),
    Navigating(Res.string.speak_navigating),
    NavigationFailed(Res.string.speak_navigation_failed),
    NoMusicPlayer(Res.string.speak_no_music_player),
    LlmNotConfigured(Res.string.speak_llm_not_configured),
    LlmFailed(Res.string.speak_llm_failed),
}
