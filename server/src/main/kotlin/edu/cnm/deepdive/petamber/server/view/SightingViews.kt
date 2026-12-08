package edu.cnm.deepdive.petamber.server.view

import jakarta.validation.groups.Default

internal class SightingViews {

    internal interface Public : AlertViews.Public

    internal interface Create : Default

    internal interface Update

}
