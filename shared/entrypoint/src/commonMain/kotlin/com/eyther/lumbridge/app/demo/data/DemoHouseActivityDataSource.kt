package com.eyther.lumbridge.app.demo.data

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
import com.eyther.lumbridge.features.notes.domain.datasource.HouseActivityDataSource
import kotlinx.coroutines.flow.flowOf

class DemoHouseActivityDataSource(private val context: HouseholdContextDomain) :
    HouseActivityDataSource {
    override fun stream() = flowOf(AppResult.Success(demoHouseActivity(context = context)))
}
