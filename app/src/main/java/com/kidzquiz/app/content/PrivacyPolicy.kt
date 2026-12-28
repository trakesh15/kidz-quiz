package com.kidzquiz.app.content

/**
 * The privacy policy shown inside the app. Keep it the same as store/privacy-policy.html;
 * PrivacyPolicyTest checks that they match. Release builds stop until the three details are filled in.
 */
object PrivacyPolicy {
    private const val EFFECTIVE_DATE = "[DATE]"
    private const val DEVELOPER = "[DEVELOPER NAME, AS SHOWN ON GOOGLE PLAY]"
    private const val CONTACT_EMAIL = "[CONTACT EMAIL]"

    /** One block per line: "# " starts a heading and "• " starts a list item. */
    val blocks: List<String> = """
Effective date: $EFFECTIVE_DATE
This privacy policy is for Kidz Quiz, an Android quiz app for children made by $DEVELOPER ("we").
In short: we do not collect, receive, share or sell any personal information from anyone who uses Kidz Quiz, including children.
# What the app stores on your device
• The nickname typed in by the player. It does not need to be a real name.
• The chosen grade.
• The best score for each level.
• The stickers won and the date of each one.
The app uses this only to show the player's progress. It is kept in the app's private storage on your device and is never sent to us. The app does not have permission to use the internet, and it turns off Android's cloud backup for this information.
# What the app does not do
• It has no ads, analytics or tracking.
• It has no accounts, chat, links to social media or in-app purchases.
• It does not ask for location, contacts, camera, microphone or photos.
# Reading words aloud
When a player taps "Hear the word", the app passes that spelling word to the text-to-speech service already on your device, which reads it aloud. The app does not pass on the nickname, scores or anything else about the player. That service is provided by your device or by another company, such as Google, and has its own privacy policy.
# Google Play
If you install Kidz Quiz from Google Play, Google handles information about your download under Google's Privacy Policy. Google may give us general statistics, such as the number of installs, and crash reports. We do not use these to identify anyone.
# Keeping and deleting information
The information stays on your device until you delete it. To delete it all, uninstall Kidz Quiz, or open your device's Settings, find Kidz Quiz under Apps, and clear its storage. We hold no copy, so there is nothing for us to delete.
# Security
Android keeps the app's private storage separate from other apps. Anyone who can use your unlocked device can open the app and see the nickname and progress.
# Changes to this policy
If the app changes how it handles information, we will update this page and its effective date before the change takes effect.
# Contact
For any question about privacy, email $CONTACT_EMAIL.
""".trim().lines()
}
