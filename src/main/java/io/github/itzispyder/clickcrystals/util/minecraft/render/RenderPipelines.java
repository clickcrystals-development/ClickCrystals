package io.github.itzispyder.clickcrystals.util.minecraft.render;

import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.renderer.BindGroupLayouts;

public class RenderPipelines {
    
    public static final ColorTargetState WITH_BLEND = new ColorTargetState(BlendFunction.TRANSLUCENT);
    public static final DepthStencilState DEPTH_NONE = new DepthStencilState(CompareOp.ALWAYS_PASS, false);
    public static final DepthStencilState DEPTH_LEQUAL = new DepthStencilState(CompareOp.LESS_THAN_OR_EQUAL, true);

    private static final RenderPipeline.Snippet FILLED_SNIPPET = RenderPipeline.builder(net.minecraft.client.renderer.pipeline.RenderPipelines.GLOBALS_SNIPPET)
            .withBindGroupLayout(BindGroupLayouts.PROJECTION)
            .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
            .withVertexShader("core/position_color")
            .withFragmentShader("core/position_color")
            .buildSnippet();

    private static final RenderPipeline.Snippet TEXTURED_SNIPPET = RenderPipeline.builder(net.minecraft.client.renderer.pipeline.RenderPipelines.GLOBALS_SNIPPET)
            .withBindGroupLayout(BindGroupLayouts.PROJECTION)
            .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
            .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
            .withVertexShader("core/position_tex_color")
            .withFragmentShader("core/position_tex_color")
            .buildSnippet();

    public static final RenderPipeline PIPELINE_LINES = RenderPipeline.builder(FILLED_SNIPPET)
            .withLocation("pipeline/global_lines_pipeline")
            .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
            .withPrimitiveTopology(PrimitiveTopology.DEBUG_LINES)
            .withColorTargetState(WITH_BLEND)
            .withCull(false)
            .withDepthStencilState(DEPTH_NONE)
            .build();

    public static final RenderPipeline PIPELINE_LINES_STRIP = RenderPipeline.builder(FILLED_SNIPPET)
            .withLocation("pipeline/global_lines_pipeline")
            .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
            .withPrimitiveTopology(PrimitiveTopology.DEBUG_LINE_STRIP)
            .withColorTargetState(WITH_BLEND)
            .withCull(false)
            .withDepthStencilState(DEPTH_NONE)
            .build();

    public static final RenderPipeline PIPELINE_QUADS = RenderPipeline.builder(FILLED_SNIPPET)
            .withLocation("pipeline/global_fill_pipeline")
            .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
            .withPrimitiveTopology(PrimitiveTopology.QUADS)
            .withColorTargetState(WITH_BLEND)
            .withCull(false)
            .withDepthStencilState(DEPTH_NONE)
            .build();

    public static final RenderPipeline PIPELINE_TRI_FAN = RenderPipeline.builder(FILLED_SNIPPET)
            .withLocation("pipeline/global_fill_pipeline")
            .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
            .withPrimitiveTopology(PrimitiveTopology.TRIANGLE_FAN)
            .withColorTargetState(WITH_BLEND)
            .withCull(false)
            .withDepthStencilState(DEPTH_NONE)
            .build();

    public static final RenderPipeline PIPELINE_TRI_STRIP = RenderPipeline.builder(FILLED_SNIPPET)
            .withLocation("pipeline/global_fill_pipeline")
            .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
            .withPrimitiveTopology(PrimitiveTopology.TRIANGLE_STRIP)
            .withColorTargetState(WITH_BLEND)
            .withCull(false)
            .withDepthStencilState(DEPTH_NONE)
            .build();

    public static final RenderPipeline PIPELINE_TRI = RenderPipeline.builder(FILLED_SNIPPET)
            .withLocation("pipeline/global_fill_pipeline")
            .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
            .withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
            .withColorTargetState(WITH_BLEND)
            .withCull(false)
            .withDepthStencilState(DEPTH_NONE)
            .build();

    public static final RenderPipeline PIPELINE_TEX_QUADS = RenderPipeline.builder(TEXTURED_SNIPPET)
            .withLocation("pipeline/gui_textured")
            .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR)
            .withPrimitiveTopology(PrimitiveTopology.QUADS)
            .withColorTargetState(WITH_BLEND)
            .withCull(false)
            .withDepthStencilState(DEPTH_NONE)
            .build();

    public static final RenderPipeline PIPELINE_TEX_TRI_FAN = RenderPipeline.builder(TEXTURED_SNIPPET)
            .withLocation("pipeline/gui_textured")
            .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR)
            .withPrimitiveTopology(PrimitiveTopology.TRIANGLE_FAN)
            .withColorTargetState(WITH_BLEND)
            .withCull(false)
            .withDepthStencilState(DEPTH_NONE)
            .build();

    public static final RenderPipeline PIPELINE_TRI_STRIP_CULL = RenderPipeline.builder(FILLED_SNIPPET)
            .withLocation("pipeline/global_fill_pipeline")
            .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
            .withPrimitiveTopology(PrimitiveTopology.TRIANGLE_STRIP)
            .withColorTargetState(WITH_BLEND)
            .withCull(true)
            .withDepthStencilState(DEPTH_LEQUAL)
            .build();

    public static final RenderPipeline PIPELINE_TRI_FAN_CULL = RenderPipeline.builder(FILLED_SNIPPET)
            .withLocation("pipeline/global_fill_pipeline")
            .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
            .withPrimitiveTopology(PrimitiveTopology.TRIANGLE_FAN)
            .withColorTargetState(WITH_BLEND)
            .withCull(false)
            .withDepthStencilState(DEPTH_LEQUAL)
            .build();

    public static final RenderPipeline PIPELINE_QUADS_CULL = RenderPipeline.builder(FILLED_SNIPPET)
            .withLocation("pipeline/global_fill_pipeline")
            .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
            .withPrimitiveTopology(PrimitiveTopology.QUADS)
            .withColorTargetState(WITH_BLEND)
            .withCull(false)
            .withDepthStencilState(DEPTH_LEQUAL)
            .build();

    public static final RenderPipeline PIPELINE_LINES_CULL = RenderPipeline.builder(FILLED_SNIPPET)
            .withLocation("pipeline/global_lines_pipeline")
            .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
            .withPrimitiveTopology(PrimitiveTopology.DEBUG_LINES)
            .withColorTargetState(WITH_BLEND)
            .withCull(false)
            .withDepthStencilState(DEPTH_LEQUAL)
            .build();

    public static final GuiPipeline GUI_QUADS = GuiPipeline.of(() -> PIPELINE_QUADS);
    public static final GuiPipeline GUI_TEX_QUADS = GuiPipeline.of(() -> PIPELINE_TEX_QUADS);
}
