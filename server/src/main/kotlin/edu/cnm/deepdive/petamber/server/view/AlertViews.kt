package edu.cnm.deepdive.petamber.server.view

import jakarta.validation.groups.Default

internal class AlertViews {

    internal interface Public : UserProfileViews.Public

    internal interface Create : Default

    internal interface Update

}
