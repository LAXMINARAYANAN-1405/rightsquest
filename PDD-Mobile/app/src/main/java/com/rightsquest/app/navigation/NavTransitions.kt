package com.rightsquest.app.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut

/** Frontend PRD §1.7 — slide horizontal for onboarding forward/back */
private const val TRANSITION_MS = 300

fun AnimatedContentTransitionScope<*>.onboardingForwardEnter(): EnterTransition =
    slideIntoContainer(
        towards = AnimatedContentTransitionScope.SlideDirection.Start,
        animationSpec = tween(TRANSITION_MS),
    ) + fadeIn(tween(TRANSITION_MS))

fun AnimatedContentTransitionScope<*>.onboardingForwardExit(): ExitTransition =
    slideOutOfContainer(
        towards = AnimatedContentTransitionScope.SlideDirection.Start,
        animationSpec = tween(TRANSITION_MS),
    ) + fadeOut(tween(TRANSITION_MS))

fun AnimatedContentTransitionScope<*>.onboardingBackEnter(): EnterTransition =
    slideIntoContainer(
        towards = AnimatedContentTransitionScope.SlideDirection.End,
        animationSpec = tween(TRANSITION_MS),
    ) + fadeIn(tween(TRANSITION_MS))

fun AnimatedContentTransitionScope<*>.onboardingBackExit(): ExitTransition =
    slideOutOfContainer(
        towards = AnimatedContentTransitionScope.SlideDirection.End,
        animationSpec = tween(TRANSITION_MS),
    ) + fadeOut(tween(TRANSITION_MS))
