package com.odtheking.odin.utils.render

import com.mojang.blaze3d.pipeline.RenderPipeline
import com.mojang.blaze3d.vertex.DefaultVertexFormat
import com.mojang.renderpearl.api.pipeline.*
import net.minecraft.client.gui.GuiPipeline
import net.minecraft.client.renderer.pipeline.RenderPipelines
import net.minecraft.resources.Identifier
import java.util.*

object CustomRenderPipelines {
    private val NO_DEPTH = Optional.empty<DepthStencilState>()
    private val DEPTH_WRITE = DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, true)
    private val TRANSLUCENT = ColorTargetState(BlendFunction.TRANSLUCENT)

    val linesSnippet = RenderPipeline.builder()
        .withVertexShader("core/rendertype_lines")
        .withFragmentShader("core/rendertype_lines")
        .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR_NORMAL_LINE_WIDTH)
        .withPrimitiveTopology(PrimitiveTopology.LINES)
        .buildSnippet()
    
    val LINES_TRANSLUCENT_DEPTH = RenderPipelines.dynamicPipeline(
        null,
        "odin/lines_translucent_depth"
    ) {
        RenderPipeline.builder(linesSnippet)
            .withDepthStencilState(DEPTH_WRITE)
            .withColorTargetState(TRANSLUCENT)
            .withLocation("odin/lines_translucent_depth")
            .build()
    }

    val LINES_ESP = RenderPipelines.dynamicPipeline(
        null,
        "odin/lines_esp"
    ) {
        RenderPipeline.builder(linesSnippet)
            .withDepthStencilState(NO_DEPTH)
            .withColorTargetState(ColorTargetState.DEFAULT)
            .withLocation("odin/lines_esp")
            .build()
    }

    val LINES_TRANSLUCENT_ESP = RenderPipelines.dynamicPipeline(
        null,
        "odin/lines_translucent_esp"
    ) {
        RenderPipeline.builder(linesSnippet)
            .withDepthStencilState(NO_DEPTH)
            .withColorTargetState(TRANSLUCENT)
            .withLocation("odin/lines_translucent_esp")
            .build()
    }

    val QUADS_OPAQUE = RenderPipelines.dynamicPipeline(
        null,
        "odin/quads_opaque"
    ) {
        RenderPipeline.builder(linesSnippet)//TODO line =/= cube
            .withDepthStencilState(DEPTH_WRITE)
            .withCull(false)
            .withLocation("odin/quads_opaque")
            .build()
    }

    val QUADS_ESP = RenderPipelines.dynamicPipeline(
        null,
        "odin/quads_esp"
    ) {
        RenderPipeline.builder(linesSnippet)//TODO line =/= cube
            .withDepthStencilState(NO_DEPTH)
            .withCull(false)
            .withLocation("odin/quads_esp")
            .build()
    }

    val QUADS_TRANSLUCENT = RenderPipelines.dynamicPipeline(
        null,
        "odin/quads_translucent"
    ) {
        RenderPipeline.builder(linesSnippet)//TODO line =/= cube
            .withDepthStencilState(DEPTH_WRITE)
            .withColorTargetState(TRANSLUCENT)
            .withCull(false)
            .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
            .withPrimitiveTopology(PrimitiveTopology.QUADS)
            .withLocation("odin/quads_translucent")
            .build()
    }

    val QUADS_TRANSLUCENT_ESP = RenderPipelines.dynamicPipeline(
        null,
        "odin/quads_translucent_esp"
    ) {
        RenderPipeline.builder(linesSnippet)//TODO line =/= cube
            .withDepthStencilState(NO_DEPTH)
            .withColorTargetState(TRANSLUCENT)
            .withCull(false)
            .withLocation("odin/quads_translucent_esp")
            .build()
    }

//    val OIT_LINES_ESP = RenderPipelines.precompiled(
//        RenderPipeline.builder(OIT_SNIPPET)//RenderPipelines.OIT_DEBUG_FILLED_SNIPPET
//            .withLocation("odin_lines_esp")
//            .build(),
//        RenderPassLayouts.COLOR_DEPTH
//    )
//
//    val OIT_QUADS_ESP = RenderPipelines.precompiled(
//        RenderPipeline.builder(OIT_SNIPPET)//RenderPipelines.OIT_DEBUG_FILLED_SNIPPET
//            .withLocation("odin_quads_esp")
//            .withDepthStencilState(DepthStencilState(CompareOp.ALWAYS_PASS,true))
//            //T O D O this is most likelly very wrong
//            .build(),
//        RenderPassLayouts.COLOR_DEPTH
//    )

    val PIPELINE_ROUND_RECT: GuiPipeline = roundRect("round_rect",GuiPipeline.DEFAULT)
    val PIPELINE_ROUND_RECT_TEXTURED: GuiPipeline = roundRect("round_rect_textured", GuiPipeline.TEXTURED)
    val PIPELINE_ROUND_RECT_SHADOW: GuiPipeline = roundRect("round_rect_shadow",GuiPipeline.DEFAULT)

    private fun roundRect(name:String,snippet:GuiPipeline): GuiPipeline = GuiPipeline.of{
        RenderPipelines.dynamicPipeline(
            null,
            "odin/quads_translucent_esp"
        ) {
            RenderPipeline.builder(linesSnippet)
                //TODO line =/= rectangle
                .withLocation(Identifier.fromNamespaceAndPath("odin", "pipeline/$name"))
                .withFragmentShader(Identifier.fromNamespaceAndPath("odin", "core/$name"))
                .withVertexShader(Identifier.fromNamespaceAndPath("odin", "core/round_rect"))
                .withVertexBinding(0, RoundedRectRenderer.FORMAT)
                .build()
        }
    }
}