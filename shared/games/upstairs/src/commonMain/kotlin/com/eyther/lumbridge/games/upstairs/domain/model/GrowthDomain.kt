package com.eyther.lumbridge.games.upstairs.domain.model

/** @param by how much [on] adds. Below 0 it shrinks, and null starts it over. */
data class GrowthDomain(val on: GrowthEventDomain, val by: Int?)
