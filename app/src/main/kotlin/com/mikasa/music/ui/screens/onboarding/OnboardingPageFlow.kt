package com.mikasa.music.ui.screens.onboarding

enum class OnboardingPage {
    Welcome,
    DevicePerformance,
    GestureNavigation,
    Account,
    Artists,
}

object OnboardingPageFlowPolicy {
    fun pages(includeDevicePerformance: Boolean): List<OnboardingPage> = buildList {
        add(OnboardingPage.Welcome)
        if (includeDevicePerformance) add(OnboardingPage.DevicePerformance)
        add(OnboardingPage.GestureNavigation)
        add(OnboardingPage.Account)
        add(OnboardingPage.Artists)
    }
}
