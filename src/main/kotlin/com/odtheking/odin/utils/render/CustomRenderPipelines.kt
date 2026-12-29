package com.odtheking.odin.utils.render

import com.mojang.blaze3d.pipeline.RenderPipeline
import com.mojang.blaze3d.vertex.DefaultVertexFormat
import com.mojang.blaze3d.vertex.VertexFormat
import com.mojang.renderpearl.api.GpuFormat
import com.mojang.renderpearl.api.pipeline.*
import net.minecraft.client.gui.GuiPipeline
import net.minecraft.client.renderer.BindGroupLayouts
import net.minecraft.client.renderer.pipeline.RenderPipelines
import net.minecraft.client.renderer.pipeline.RenderPipelines.GLOBALS_SNIPPET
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
    
    val quadsSnippet = RenderPipeline.builder()
        .withVertexShader("core/rendertype_quads")
        .withFragmentShader("core/rendertype_quads")
        .withVertexBinding(0, DefaultVertexFormat.BLOCK)
        .withPrimitiveTopology(PrimitiveTopology.QUADS)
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
        RenderPipeline.builder(quadsSnippet)
            .withDepthStencilState(DEPTH_WRITE)
            .withCull(false)
            .withLocation("odin/quads_opaque")
            .build()
    }

    val QUADS_ESP = RenderPipelines.dynamicPipeline(
        null,
        "odin/quads_esp"
    ) {
        RenderPipeline.builder(quadsSnippet)
            .withDepthStencilState(NO_DEPTH)
            .withCull(false)
            .withLocation("odin/quads_esp")
            .build()
    }

    val QUADS_TRANSLUCENT = RenderPipelines.dynamicPipeline(
        null,
        "odin/quads_translucent"
    ) {
        RenderPipeline.builder(quadsSnippet)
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
        RenderPipeline.builder(quadsSnippet)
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
    
//    val roundRectSnippet = RenderPipeline.builder()
//        .withVertexShader(Identifier.fromNamespaceAndPath("odin", "core/round_rect"))
//        .withVertexBinding(0, RoundedRectRenderer.FORMAT)
//
//        .withPrimitiveTopology(PrimitiveTopology.QUADS)
//        .buildSnippet()

    val vertexBinding = VertexFormat.builder(0)
        .addAttribute("Position", GpuFormat.RGB32_FLOAT)
        .addAttribute("Color", GpuFormat.RGBA8_UNORM)
        .addAttribute("UV0", GpuFormat.RG32_FLOAT)
        .addAttribute("UV1", GpuFormat.RG16_SINT)
        .addAttribute("UV2", GpuFormat.RG16_SINT)
        .addAttribute("LineWidth", GpuFormat.R32_FLOAT)
        .build()
    //dont question it its easier than access widener
    
    
    val guiSnippet = RenderPipeline.builder(GLOBALS_SNIPPET)
        .withBindGroupLayout(BindGroupLayouts.PROJECTION)
        .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
        .withColorTargetState(ColorTargetState.DEFAULT) //TODO not vanilla but mayb?
        .withPrimitiveTopology(PrimitiveTopology.QUADS)
        .withVertexShader(Identifier.fromNamespaceAndPath("odin", "core/round_rect"))
    
        .withVertexBinding(0, vertexBinding)
        
        .buildSnippet()
    val texturedGuiSnippet = RenderPipeline.builder(guiSnippet)
        .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
        .withVertexBinding(0, DefaultVertexFormat.BLOCK)
        .buildSnippet()

    
    val PIPELINE_ROUND_RECT: GuiPipeline = roundRect("round_rect",guiSnippet)
    val PIPELINE_ROUND_RECT_TEXTURED: GuiPipeline = roundRect("round_rect_textured", texturedGuiSnippet)
    val PIPELINE_ROUND_RECT_SHADOW: GuiPipeline = roundRect("round_rect_shadow",guiSnippet)
    
    
    private fun roundRect(name:String,snippet:RenderPipeline.Snippet): GuiPipeline = GuiPipeline.of{
        RenderPipelines.dynamicPipeline(
            null,
            "odin/$name"
            //Identifier.fromNamespaceAndPath("odin",name).toShortString()
            //TODO its 1 of those 2 trust
        ) {
            RenderPipeline.builder(snippet)
                .withLocation(Identifier.fromNamespaceAndPath("odin", "pipeline/$name"))
                .withFragmentShader(Identifier.fromNamespaceAndPath("odin", "core/$name"))
                .build()
        }
    }
}