package com.odtheking.odin.utils.render

import net.minecraft.client.renderer.rendertype.LayeringTransform
import net.minecraft.client.renderer.rendertype.RenderSetup
import net.minecraft.client.renderer.rendertype.RenderType

object CustomRenderType {

    // RenderTypes.LINES, RenderTypes.LINES_TRANSLUCENT || LINES_ESP, LINES_TRANSLUCENT_ESP

    val LINES_ESP: RenderType = RenderType.create(
        "lines-esp",
        RenderSetup.builder{CustomRenderPipelines.LINES_ESP}
            .setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING)
            .createRenderSetup()
    )

    val LINES_TRANSLUCENT_DEPTH: RenderType = RenderType.create(
        "lines-translucent-depth",
        RenderSetup.builder{CustomRenderPipelines.LINES_TRANSLUCENT_DEPTH}
            //.setOitPipelines(RenderPipelines.OIT_LINES_TRANSLUCENT)
            //TODO see below
            .setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING)
            .createRenderSetup()
    )

    val LINES_TRANSLUCENT_ESP: RenderType = RenderType.create(
        "lines-translucent-esp",
        RenderSetup.builder{CustomRenderPipelines.LINES_TRANSLUCENT_ESP}
            //.setOitPipelines(CustomRenderPipelines.OIT_LINES_ESP)
            //TODO see below
            .createRenderSetup()
    )

    // RenderTypes.DEBUG_FILLED_BOX / RenderTypes.debugFilledBox() || QUADS_OPAQUE / QUADS_TRANSLUCENT / QUADS_ESP / QUADS_TRANSLUCENT_ESP

    val QUADS_OPAQUE: RenderType = RenderType.create(
        "quads-opaque",
        RenderSetup.builder{CustomRenderPipelines.QUADS_OPAQUE}
            //.setOitPipelines(RenderPipelines.OIT_DEBUG_FILLED_BOX)
            //TODO i just want it to build man
            .setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING)
            .sortOnUpload()
            .createRenderSetup()
    )

    val QUADS_TRANSLUCENT: RenderType = RenderType.create(
        "quads-translucent",
        RenderSetup.builder{CustomRenderPipelines.QUADS_TRANSLUCENT}
            //.setOitPipelines(RenderPipelines.OIT_DEBUG_FILLED_BOX)
            //TODO see above
            .setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING)
            .sortOnUpload()
            .createRenderSetup()
    )

    val QUADS_ESP: RenderType = RenderType.create(
        "quads-esp",
        RenderSetup.builder{CustomRenderPipelines.QUADS_ESP}
            //.setOitPipelines(CustomRenderPipelines.OIT_QUADS_ESP)
            //TODO see above
            .sortOnUpload()
            .createRenderSetup()
    )

    val QUADS_TRANSLUCENT_ESP: RenderType = RenderType.create(
        "quads-translucent-esp",
        RenderSetup.builder{CustomRenderPipelines.QUADS_TRANSLUCENT_ESP}
            //.setOitPipelines(CustomRenderPipelines.OIT_QUADS_ESP)
            //TODO see above
            .sortOnUpload()
            .createRenderSetup()
    )
}