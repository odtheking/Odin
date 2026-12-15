package com.odtheking.odin.utils.render

import com.mojang.blaze3d.pipeline.RenderPipeline
import com.mojang.blaze3d.vertex.DefaultVertexFormat
import com.mojang.renderpearl.api.pipeline.*
import net.minecraft.client.renderer.RenderPassLayouts
import net.minecraft.client.renderer.RenderPipelines
import net.minecraft.client.renderer.oit.OitPipelineSet
import net.minecraft.client.renderer.pipeline.RenderPipelines
import net.minecraft.resources.Identifier
import java.util.*

object CustomRenderPipelines {
    private val NO_DEPTH = Optional.empty<DepthStencilState>()
    private val DEPTH_WRITE = DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, true)
    private val TRANSLUCENT = ColorTargetState(BlendFunction.TRANSLUCENT)

    val LINES_TRANSLUCENT_DEPTH = RenderPipelines.precompiled(
        RenderPipeline.builder(RenderPipelines.LINES_SNIPPET)
            .withDepthStencilState(DEPTH_WRITE)
            .withColorTargetState(TRANSLUCENT)
            .withLocation("odin/lines_translucent_depth")
            .build(),
        RenderPassLayouts.COLOR_DEPTH
    )

    val LINES_ESP = RenderPipelines.precompiled(
        RenderPipeline.builder(RenderPipelines.LINES_SNIPPET)
            .withDepthStencilState(NO_DEPTH)
            .withColorTargetState(ColorTargetState.DEFAULT)
            .withLocation("odin/lines_esp")
            .build(),
        RenderPassLayouts.COLOR_DEPTH
    )

    val LINES_TRANSLUCENT_ESP = RenderPipelines.precompiled(
        RenderPipeline.builder(RenderPipelines.LINES_SNIPPET)
            .withDepthStencilState(NO_DEPTH)
            .withColorTargetState(TRANSLUCENT)
            .withLocation("odin/lines_translucent_esp")
            .build(),
        RenderPassLayouts.COLOR_DEPTH
    )

    val QUADS_OPAQUE = RenderPipelines.precompiled(
        RenderPipeline.builder(RenderPipelines.DEBUG_FILLED_SNIPPET)
            .withDepthStencilState(DEPTH_WRITE)
            .withCull(false)
            .withLocation("odin/quads_opaque")
            .build(),
        RenderPassLayouts.COLOR_DEPTH
    )

    val QUADS_ESP = RenderPipelines.precompiled(
        RenderPipeline.builder(RenderPipelines.DEBUG_FILLED_SNIPPET)
            .withDepthStencilState(NO_DEPTH)
            .withCull(false)
            .withLocation("odin/quads_esp")
            .build(),
        RenderPassLayouts.COLOR_DEPTH
    )

    val QUADS_TRANSLUCENT = RenderPipelines.precompiled(
        RenderPipeline.builder(RenderPipelines.DEBUG_FILLED_SNIPPET)
            .withDepthStencilState(DEPTH_WRITE)
            .withColorTargetState(TRANSLUCENT)
            .withCull(false)
            .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
            .withPrimitiveTopology(PrimitiveTopology.QUADS)
            .withLocation("odin/quads_translucent")
            .build(),
        RenderPassLayouts.COLOR_DEPTH
    )

    val QUADS_TRANSLUCENT_ESP = RenderPipelines.precompiled(
        RenderPipeline.builder(RenderPipelines.DEBUG_FILLED_SNIPPET)
            .withDepthStencilState(NO_DEPTH)
            .withColorTargetState(TRANSLUCENT)
            .withCull(false)
            .withLocation("odin/quads_translucent_esp")
            .build(),
        RenderPassLayouts.COLOR_DEPTH
    )

    val OIT_LINES_ESP: OitPipelineSet = RenderPipelines.register(
        OitPipelineSet.builder("odin_lines_esp", RenderPipeline.builder(RenderPipelines.OIT_LINES_SNIPPET))
            .withoutDepthTest()
            .build()
    )

    val OIT_QUADS_ESP: OitPipelineSet = RenderPipelines.register(
        OitPipelineSet.builder("odin_quads_esp", RenderPipeline.builder(RenderPipelines.OIT_DEBUG_FILLED_SNIPPET))
            .withoutDepthTest()
            .build()
    )

    val PIPELINE_ROUND_RECT: RenderPipeline = roundRect("round_rect", RenderPipelines.GUI_SNIPPET)
    val PIPELINE_ROUND_RECT_TEXTURED: RenderPipeline = roundRect("round_rect_textured", RenderPipelines.GUI_TEXTURED_SNIPPET)
    val PIPELINE_ROUND_RECT_SHADOW: RenderPipeline = roundRect("round_rect_shadow", RenderPipelines.GUI_SNIPPET)

    private fun roundRect(name: String, snippet: RenderPipeline.Snippet): RenderPipeline = RenderPipelines.register(
        RenderPipeline.builder(snippet)
            .withLocation(Identifier.fromNamespaceAndPath("odin", "pipeline/$name"))
            .withFragmentShader(Identifier.fromNamespaceAndPath("odin", "core/$name"))
            .withVertexShader(Identifier.fromNamespaceAndPath("odin", "core/round_rect"))
            .withVertexBinding(0, RoundedRectRenderer.FORMAT)
            .build()
    )
}