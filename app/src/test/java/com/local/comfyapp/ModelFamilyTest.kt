package com.local.comfyapp

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import androidx.compose.ui.graphics.Color
import org.json.JSONArray
import org.json.JSONObject

class ModelFamilyTest {
    @Test
    fun recentWorkflowTracksSelectionsAndIncludesTurboVariants() {
        val old = listOf("Flux2Klein9B:FluxEdit", "QwenImage21:Qwen21Pruna8Step")
        val qwenPose = recentWorkflowKeysAfterSelection(old, ModelFamily.QwenImage21, WorkflowMode.Qwen21StandardPoseTransfer)
        assertEquals("QwenImage21:Qwen21StandardPoseTransfer", qwenPose.first())

        val turboQ8 = recentWorkflowKeysAfterSelection(qwenPose, ModelFamily.QwenImage21, WorkflowMode.Qwen21TurboQ8Edit)
        assertEquals("QwenImage21:Qwen21TurboQ8Edit", turboQ8.first())
        assertEquals(5, recentWorkflowKeysAfterSelection(turboQ8, ModelFamily.WanVideo, WorkflowMode.VideoPersonReplace).size)
    }

    @Test
    fun recentsKeepMoreThanFourDistinctWorkflows() {
        val modes = listOf(WorkflowMode.Qwen21StandardCreate, WorkflowMode.QwenEdit,
            WorkflowMode.Qwen21StandardPoseTransfer, WorkflowMode.Qwen21TurboQ8Edit,
            WorkflowMode.Qwen21Pruna8Step)
        val recent = modes.fold(emptyList<String>()) { items, mode ->
            recentWorkflowKeysAfterSelection(items, ModelFamily.QwenImage21, mode)
        }
        assertEquals(5, recent.size)
        assertEquals("QwenImage21:Qwen21Pruna8Step", recent.first())
    }

    @Test
    fun temporaryComfyUiHealthTimeoutDoesNotImmediatelyDropKnownConnection() {
        assertTrue(shouldRetainConnectionDuringTransientFailure(true, 10_000L, 20_000L))
        assertFalse(shouldRetainConnectionDuringTransientFailure(true, 10_000L, 40_000L))
        assertFalse(shouldRetainConnectionDuringTransientFailure(false, 10_000L, 20_000L))
        assertFalse(shouldRetainConnectionDuringTransientFailure(true, 0L, 20_000L))
    }

    @Test
    fun lightAndDarkThemeTextAndStatusAccentsMeetContrastTarget() {
        try {
            listOf(false, true).forEach { dark ->
                GalleryPalette.darkTheme = dark
                listOf(
                    GalleryPalette.Ink to GalleryPalette.Canvas,
                    GalleryPalette.Ink to GalleryPalette.White,
                    GalleryPalette.Muted to GalleryPalette.White,
                    GalleryPalette.OnPrimary to GalleryPalette.Coral,
                    GalleryPalette.Teal to GalleryPalette.Canvas,
                    GalleryPalette.Warning to GalleryPalette.WarningSurface,
                    GalleryPalette.Error to GalleryPalette.ErrorSurface
                ).forEach { (foreground, background) ->
                    assertTrue("Contrast below 4.5:1 for dark=$dark", contrastRatio(foreground, background) >= 4.5)
                }
            }
        } finally {
            GalleryPalette.darkTheme = false
        }
    }

    private fun contrastRatio(first: Color, second: Color): Double {
        fun luminance(color: Color): Double {
            fun linear(channel: Float): Double {
                val value = channel.toDouble()
                return if (value <= 0.04045) value / 12.92 else Math.pow((value + 0.055) / 1.055, 2.4)
            }
            return 0.2126 * linear(color.red) + 0.7152 * linear(color.green) + 0.0722 * linear(color.blue)
        }
        val a = luminance(first)
        val b = luminance(second)
        return (maxOf(a, b) + 0.05) / (minOf(a, b) + 0.05)
    }

    @Test
    fun legacyModesMigrateToTheirOwningModelFamily() {
        assertEquals(ModelFamily.Flux2Klein9B, WorkflowMode.FluxEdit.legacyModelFamily())
        assertEquals(ModelFamily.LegacyQwen, WorkflowMode.QwenEdit.legacyModelFamily())
        assertEquals(ModelFamily.QwenImage21, WorkflowMode.Qwen21StandardPoseTransfer.legacyModelFamily())
        assertEquals(ModelFamily.WanVideo, WorkflowMode.VideoPersonReplace.legacyModelFamily())
    }

    @Test
    fun qwen21WorkspaceHasCommonAndMoreModes() {
        val modes = ModelFamily.QwenImage21.workspaceModes()
        assertTrue(WorkflowMode.Qwen21StandardCreate in modes)
        assertTrue(WorkflowMode.QwenEdit in modes)
        assertTrue(WorkflowMode.Qwen21StandardPoseTransfer in modes)
        assertTrue(WorkflowMode.Qwen21MultiReference in modes)
        assertTrue(WorkflowMode.Qwen21StandardCharacterSheet in modes)
        assertTrue(WorkflowMode.Qwen21Pruna8Step in modes)
        assertEquals("Create — Standard", ModelFamily.QwenImage21.workflowLabel(WorkflowMode.Qwen21StandardCreate))
        assertEquals("Edit — Standard", ModelFamily.QwenImage21.workflowLabel(WorkflowMode.QwenEdit))
        assertTrue(modes.all { mode ->
            val description = ModelFamily.QwenImage21.workflowDescription(mode)
            !description.contains("2511", ignoreCase = true) && !description.contains("Lightning", ignoreCase = true)
        })
        assertEquals("Text to image · standard sampler, no Pruna · Qwen Image 2.1", ModelFamily.QwenImage21.workflowDescription(WorkflowMode.Qwen21StandardCreate))
        assertEquals("qwen_21_create_api.json", ModelFamily.QwenImage21.workflowGraphAsset(WorkflowMode.Qwen21StandardCreate))
        assertEquals("qwen_21_pose_api.json", ModelFamily.QwenImage21.workflowGraphAsset(WorkflowMode.Qwen21StandardPoseTransfer))
        assertEquals("Pruna 8-Step (Experimental)", ModelFamily.QwenImage21.workflowLabel(WorkflowMode.Qwen21Pruna8Step))
        assertTrue(ModelFamily.QwenImage21.workflowDescription(WorkflowMode.Qwen21Pruna8Step).contains("Experimental"))
        assertEquals("qwen_21_pruna_api.json", ModelFamily.QwenImage21.workflowGraphAsset(WorkflowMode.Qwen21Pruna8Step))
    }

    @Test
    fun qwen21TaskLibraryGroupsFastGraphsWithoutChangingTaskIdentity() {
        val tasks = ModelFamily.QwenImage21.workflowTasks()
        assertEquals(32, tasks.size)
        assertEquals(13, tasks.count { it.isQwen21Fast() })
        assertEquals(19, tasks.count { !it.isQwen21Fast() })
        assertEquals(tasks.size, tasks.distinct().size)
        assertTrue(WorkflowMode.Qwen21VideoEdit in tasks)
        assertTrue(WorkflowMode.Qwen21CharacterReplacementFast in tasks)
        assertTrue(WorkflowMode.Qwen21TurboCreate in tasks)
        assertTrue(WorkflowMode.Qwen21TurboEdit in tasks)
        assertTrue(WorkflowMode.Qwen21TurboQ8Create in tasks)
        assertTrue(WorkflowMode.Qwen21TurboQ8Edit in tasks)
        assertTrue(WorkflowMode.Qwen21TurboMultiReference in tasks)
        assertTrue(WorkflowMode.Qwen21TurboQ8MultiReference in tasks)
        assertEquals("Multi-reference — Turbo F16", ModelFamily.QwenImage21.workflowLabel(WorkflowMode.Qwen21TurboMultiReference))
        assertEquals("Multi-reference — Turbo Q8", ModelFamily.QwenImage21.workflowLabel(WorkflowMode.Qwen21TurboQ8MultiReference))
        assertEquals(WorkflowMode.Qwen21MultiReference, WorkflowMode.Qwen21TurboMultiReference.qwen21OriginalMode())
        assertEquals(WorkflowMode.Qwen21MultiReference, WorkflowMode.Qwen21TurboQ8MultiReference.qwen21OriginalMode())
        assertTrue(WorkflowMode.Qwen21TurboMultiReference.isQwen21Turbo())
        assertTrue(WorkflowMode.Qwen21TurboQ8MultiReference.isQwen21TurboQ8())
        assertEquals("qwen_21_edit_api.json", ModelFamily.QwenImage21.workflowGraphAsset(WorkflowMode.Qwen21TurboMultiReference))
        assertEquals("qwen_21_edit_api.json", ModelFamily.QwenImage21.workflowGraphAsset(WorkflowMode.Qwen21TurboQ8MultiReference))
        assertEquals("Multi-reference — Pruna 8-step Fast", ModelFamily.QwenImage21.workflowLabel(WorkflowMode.Qwen21MultiReferenceFast))
        assertEquals("Character Replacement — Pruna Fast", ModelFamily.QwenImage21.workflowLabel(WorkflowMode.Qwen21CharacterReplacementFast))
        assertTrue(ModelFamily.QwenImage21.workflowDescription(WorkflowMode.Qwen21CharacterReplacementFast).contains("whole source person"))
        assertTrue(ModelFamily.QwenImage21.executionSummary(
            WorkflowMode.Qwen21CharacterReplacementFast, QwenPerformanceProfile.Custom, 25
        ).contains("BFS body-swap LoRA"))
        assertEquals("qwen_21_pose_fast_api.json", ModelFamily.QwenImage21.workflowGraphAsset(WorkflowMode.Qwen21CharacterReplacementFast))
        ModelFamily.QwenImage21.workspaceModes().forEach { mode ->
            val task = mode.qwen21OriginalMode()
            assertTrue("Missing task row for $mode", task in tasks)
            if (mode.isQwen21Fast()) {
                assertEquals(task, mode.qwen21OriginalMode())
                assertEquals(mode, task.qwen21FastMode())
                assertTrue(ModelFamily.QwenImage21.workflowGraphAsset(mode)?.isNotBlank() == true)
                assertTrue(ModelFamily.QwenImage21.workflowGraphAsset(task)?.isNotBlank() == true)
            }
        }
    }

    @Test
    fun qwen21StandardAndPrunaVariantsAreSeparateChooserEntries() {
        val family = ModelFamily.QwenImage21
        assertEquals("Create — Standard", family.workflowLabel(WorkflowMode.Qwen21StandardCreate))
        assertEquals("Create — Pruna Fast", family.workflowLabel(WorkflowMode.Qwen21CreateFast))
        assertTrue(family.workflowTasks().containsAll(listOf(WorkflowMode.Qwen21StandardCreate, WorkflowMode.Qwen21CreateFast)))
        assertTrue(family.workflowDescription(WorkflowMode.Qwen21StandardCreate).contains("no Pruna"))
        assertTrue(family.workflowDescription(WorkflowMode.Qwen21CreateFast).contains("Pruna 8-step"))
        assertTrue(family.workflowGraphAsset(WorkflowMode.Qwen21StandardCreate) != family.workflowGraphAsset(WorkflowMode.Qwen21CreateFast))
    }

    @Test
    fun chooserDescriptionsDoNotExposeRemovedModelFamily() {
        ModelFamily.QwenImage21.workspaceModes().forEach { mode ->
            val text = "${ModelFamily.QwenImage21.workflowLabel(mode)} ${ModelFamily.QwenImage21.workflowDescription(mode)}"
            assertTrue("Qwen 2.1 chooser text must not claim 2511: $text", !text.contains("2511", ignoreCase = true))
            assertTrue("Qwen 2.1 chooser text must not claim Lightning: $text", !text.contains("Lightning", ignoreCase = true))
        }
        assertTrue(ModelFamily.QwenImage21.matchesWorkflowQuery(WorkflowMode.Qwen21StandardCreate, "Qwen 2.1"))
        assertTrue(ModelFamily.QwenImage21.matchesWorkflowQuery(WorkflowMode.Qwen21StandardPoseTransfer, "qwen pose"))
    }

    @Test
    fun legacy2509EditIsOnlyListedUnderLegacyQwen() {
        assertTrue(WorkflowMode.QwenEdit in ModelFamily.QwenImage21.workspaceModes())
        assertEquals(listOf(WorkflowMode.QwenEdit), ModelFamily.LegacyQwen.workspaceModes())
        assertEquals("Earlier Qwen Image Edit 2509 workflow", ModelFamily.LegacyQwen.workflowDescription(WorkflowMode.QwenEdit))
        assertEquals("qwen_edit_api.json", ModelFamily.LegacyQwen.workflowGraphAsset(WorkflowMode.QwenEdit))
        assertEquals(ModelFamily.LegacyQwen to WorkflowMode.QwenEdit,
            normalizeWorkflowSelection(ModelFamily.LegacyQwen, WorkflowMode.QwenEdit))
        assertEquals(ModelFamily.QwenImage21 to WorkflowMode.QwenEdit,
            normalizeWorkflowSelection(ModelFamily.QwenImage21, WorkflowMode.QwenEdit))
    }

    @Test
    fun legacyFamilyCannotRestoreAQwen21FastWorkflowUnderTheWrongModel() {
        assertEquals(
            ModelFamily.QwenImage21 to WorkflowMode.Qwen21EditFast,
            normalizeWorkflowSelection(ModelFamily.LegacyQwen, WorkflowMode.Qwen21EditFast)
        )
        assertEquals(
            ModelFamily.QwenImage21 to WorkflowMode.Qwen21Pruna8StepFast,
            normalizeWorkflowSelection(ModelFamily.LegacyQwen, WorkflowMode.Qwen21Pruna8StepFast)
        )
        assertEquals(
            ModelFamily.QwenImage21 to WorkflowMode.Qwen21VideoEdit,
            normalizeWorkflowSelection(ModelFamily.LegacyQwen, WorkflowMode.Qwen21VideoEdit)
        )
    }

    @Test
    fun qwen21SubmissionRejectsGgufLoaderAndAcceptsInt8ConvRot() {
        val fastGraph = JSONObject(File("src/main/assets/qwen_21_edit_fast_api.json").readText())
        validateQwen21GraphModel(fastGraph)

        val wrongGraph = JSONObject().put("1", JSONObject().put("class_type", "UnetLoaderGGUFAdvanced"))
        val error = runCatching { validateQwen21GraphModel(wrongGraph) }.exceptionOrNull()
        assertNotNull(error)
        assertTrue(error!!.message.orEmpty().contains("GGUF model loader"))
    }

    @Test
    fun qwen21DefaultsToCustomTwentyFiveStepsAndLegacyKeysAreIndependent() {
        assertEquals(QwenPerformanceProfile.Custom, ModelFamily.QwenImage21.defaultQwenProfile())
        assertEquals(25, ModelFamily.QwenImage21.defaultStepsFor(WorkflowMode.Qwen21StandardCreate))
        assertEquals(8, ModelFamily.QwenImage21.defaultStepsFor(WorkflowMode.Qwen21Pruna8Step))
        assertEquals(25, QwenPerformanceProfile.Custom.effectiveSteps(ModelFamily.QwenImage21, 25))
        assertTrue(workspaceStateKey(ModelFamily.LegacyQwen, WorkflowMode.Qwen21StandardPoseTransfer) !=
            workspaceStateKey(ModelFamily.QwenImage21, WorkflowMode.Qwen21StandardPoseTransfer))
    }

    @Test
    fun qwen21OriginalAndFastLabelsDescribeTheSamplerAndActualSubmittedSteps() {
        val family = ModelFamily.QwenImage21
        assertEquals("Fast", QwenPerformanceProfile.Fast.label)
        assertEquals("8 steps", QwenPerformanceProfile.Fast.displayLabel(family))
        assertEquals("12 steps", QwenPerformanceProfile.Balanced.displayLabel(family))
        assertEquals("Custom · 25 steps · standard sampler, no Pruna",
            family.executionSummary(WorkflowMode.Qwen21StandardCreate, QwenPerformanceProfile.Custom, 25))
        assertEquals("8 steps · standard sampler, no Pruna",
            family.executionSummary(WorkflowMode.Qwen21StandardCreate, QwenPerformanceProfile.Fast, 8))
        assertEquals("Pruna 8-step + Kitchen Attention · fixed 8 steps",
            family.executionSummary(WorkflowMode.Qwen21CreateFast, QwenPerformanceProfile.Custom, 25))
        assertEquals("Pruna adapter · fixed 8 steps",
            family.executionSummary(WorkflowMode.Qwen21Pruna8Step, QwenPerformanceProfile.Balanced, 25))
        for (mode in listOf(WorkflowMode.Qwen21SheetDesignerV12, WorkflowMode.Qwen21SheetDesignerV13, WorkflowMode.Qwen21PoseStudio)) {
            assertEquals("Pruna 8-step", QwenPerformanceProfile.Fast.displayLabel(family, mode))
            val summary = family.executionSummary(mode, QwenPerformanceProfile.Fast, 8)
            assertTrue(summary.startsWith("Experimental ·"))
            assertTrue(summary.contains("quality not validated"))
        }
        assertTrue(family.workflowDescription(WorkflowMode.Qwen21StandardCreate).contains("no Pruna"))
        assertTrue(family.workflowDescription(WorkflowMode.Qwen21CreateFast).contains("Pruna 8-step"))
    }

    @Test
    fun qwen21AssetsUseNative21NodesAndNeverSavePlaintext() {
        listOf("qwen_21_create_api.json", "qwen_21_edit_api.json", "qwen_21_pose_api.json").forEach { name ->
            val json = File("src/main/assets/$name").readText()
            assertTrue("$name must use Qwen 2.1 conditioning", json.contains("TextEncodeQwenImage21"))
            assertTrue("$name must use ComfyUI's native Qwen 2.1 checkpoint", json.contains("qwen_image_2.1_int8_convrot.safetensors"))
            assertTrue("$name must return previews for secure rewriting", json.contains("PreviewImage"))
            assertTrue("$name must not save plaintext", !json.contains("SaveImage"))
            assertTrue("$name must not use a Qwen 2511 encoder", !json.contains("TextEncodeQwenImageEdit"))
        }
    }

    @Test
    fun graphCatalogPointsToExistingWorkflowAssets() {
        val assets = File("src/main/assets")
        ModelFamily.entries.forEach { family ->
            family.workspaceModes().forEach { mode ->
                family.workflowGraphAsset(mode)?.let { name ->
                    assertTrue("Missing graph $name for ${family.name}/${mode.name}", File(assets, name).isFile)
                }
            }
        }
        assertTrue(File(assets, "qwen_edit_api.json").readText().contains("Qwen-Image-Edit-2509_fp8_e4m3fn.safetensors"))
        assertEquals("qwen_21_create_api.json", ModelFamily.QwenImage21.workflowGraphAsset(WorkflowMode.Qwen21StandardCreate))
    }

    @Test
    fun qwen21TurboGgufUsesDedicatedF16LoaderAndOfficialEightStepSampler() {
        val edit = JSONObject(File("src/main/assets/qwen_21_edit_api.json").readText())
        val create = JSONObject(File("src/main/assets/qwen_21_create_api.json").readText())
        listOf(edit, create).forEach { graph ->
            applyQwen21TurboGguf(graph)
            validateQwen21TurboGraph(graph)
            val turbo = classNodes(graph, "UnetLoaderGGUFAdvanced").single()
            assertEquals(QWEN21_TURBO_GGUF, turbo.getJSONObject("inputs").getString("unet_name"))
            assertEquals("default", turbo.getJSONObject("inputs").getString("dequant_dtype"))
            assertFalse(turbo.getJSONObject("inputs").getBoolean("patch_on_device"))
            val attention = classNodes(graph, "ModelAttentionBackend").single()
            assertEquals("comfy kitchen attention", attention.getJSONObject("inputs").getString("attention"))
            val cache = classNodes(graph, "QwenImage21Cache").single()
            assertEquals("43", cache.getJSONObject("inputs").getJSONArray("model").getString(0))
            assertEquals("auto", cache.getJSONObject("inputs").getString("device"))
            assertEquals("default", cache.getJSONObject("inputs").getString("dtype"))
            val attentionLoader = classNodes(graph, "ModelAttentionBackend").single()
                .getJSONObject("inputs").getJSONArray("model").getString(0)
            assertEquals("UnetLoaderGGUFAdvanced", graph.getJSONObject(attentionLoader).getString("class_type"))
            assertEquals("qwen3vl_8b_w4a8.safetensors", classNodes(graph, "CLIPLoader").single()
                .getJSONObject("inputs").getString("clip_name"))
            assertEquals("qwen_image_2.1_vae_bf16.safetensors", classNodes(graph, "VAELoader").single()
                .getJSONObject("inputs").getString("vae_name"))
            val sampler = classNodes(graph, "KSampler").single().getJSONObject("inputs")
            assertEquals(8, sampler.getInt("steps"))
            assertEquals(1.0, sampler.getDouble("cfg"), 0.0)
            assertEquals("euler", sampler.getString("sampler_name"))
            assertEquals("simple", sampler.getString("scheduler"))
            assertTrue(classNodes(graph, "ManualSigmas").isEmpty())
            assertTrue(classNodes(graph, "LoraLoaderModelOnly").isEmpty())
        }
        val family = ModelFamily.QwenImage21
        assertEquals(8, family.defaultStepsFor(WorkflowMode.Qwen21TurboEdit))
        assertEquals("Create — Turbo GGUF F16", family.workflowLabel(WorkflowMode.Qwen21TurboCreate))
        assertEquals("Edit — Turbo GGUF F16", family.workflowLabel(WorkflowMode.Qwen21TurboEdit))
        assertTrue(family.workflowDescription(WorkflowMode.Qwen21TurboEdit).contains("W4A8 encoder"))
        assertTrue(family.executionSummary(WorkflowMode.Qwen21TurboEdit, QwenPerformanceProfile.Custom, 25).contains("fixed 8 steps"))
        assertEquals(ModelFamily.QwenImage21 to WorkflowMode.Qwen21TurboEdit,
            normalizeWorkflowSelection(ModelFamily.LegacyQwen, WorkflowMode.Qwen21TurboEdit))
    }

    @Test
    fun qwen21TurboQ8UsesItsOwnQuantizedFileAndStaysOutOfStandardSection() {
        val modes = ModelFamily.QwenImage21.workspaceModes()
        val q8Modes = listOf(WorkflowMode.Qwen21TurboQ8Create, WorkflowMode.Qwen21TurboQ8Edit)
        assertTrue(modes.containsAll(q8Modes))
        q8Modes.forEach { mode ->
            assertTrue(mode.isQwen21Turbo())
            assertTrue(mode.isQwen21TurboQ8())
            assertEquals(8, ModelFamily.QwenImage21.defaultStepsFor(mode))
            assertTrue(ModelFamily.QwenImage21.workflowLabel(mode).contains("Q8"))
            assertTrue(ModelFamily.QwenImage21.workflowDescription(mode).contains("Q8"))
            assertTrue(ModelFamily.QwenImage21.workflowGraphAsset(mode)?.let { File("src/main/assets/$it").isFile } == true)
            assertTrue(ModelFamily.QwenImage21.usesQwenOptionalLoras(mode))
            assertTrue(workspaceStateKey(ModelFamily.QwenImage21, mode) !=
                workspaceStateKey(ModelFamily.QwenImage21, mode.qwen21TurboBaseMode()))
        }
        assertEquals(WorkflowMode.Qwen21TurboCreate, WorkflowMode.Qwen21TurboQ8Create.qwen21OriginalMode())
        assertEquals(WorkflowMode.Qwen21TurboEdit, WorkflowMode.Qwen21TurboQ8Edit.qwen21OriginalMode())
    }

    @Test
    fun qwen21TurboQ8GraphUsesGGUFQuantizedModelAndDoesNotForceFp16Dequantization() {
        listOf("qwen_21_create_api.json", "qwen_21_edit_api.json").forEach { name ->
            val graph = JSONObject(File("src/main/assets/$name").readText())
            applyQwen21TurboGguf(graph, QWEN21_TURBO_Q8_GGUF)
            validateQwen21TurboGraph(graph, QWEN21_TURBO_Q8_GGUF)
            val loader = classNodes(graph, "UnetLoaderGGUFAdvanced").single().getJSONObject("inputs")
            assertEquals(QWEN21_TURBO_Q8_GGUF, loader.getString("unet_name"))
            assertEquals("default", loader.getString("dequant_dtype"))
            assertEquals("default", loader.getString("patch_dtype"))
            assertFalse(loader.getBoolean("patch_on_device"))
            assertEquals("qwen3vl_8b_w4a8.safetensors", classNodes(graph, "CLIPLoader").single()
                .getJSONObject("inputs").getString("clip_name"))
            assertEquals("qwen_image_2.1_vae_bf16.safetensors", classNodes(graph, "VAELoader").single()
                .getJSONObject("inputs").getString("vae_name"))
        }
    }

    @Test
    fun qwen21TurboSupportsOptionalLoRAsBeforeKitchenAttentionWithoutChangingDistilledSampling() {
        val graph = JSONObject(File("src/main/assets/qwen_21_edit_api.json").readText())
        applyQwen21TurboGguf(
            graph,
            QWEN21_TURBO_Q8_GGUF,
            firstEnabled = true,
            firstName = "qwen-style.safetensors",
            firstStrength = 0.65f,
            secondEnabled = true,
            secondName = "qwen-character.safetensors",
            secondStrength = 0.4f
        )
        validateQwen21TurboGraph(graph, QWEN21_TURBO_Q8_GGUF)
        val first = graph.getJSONObject("40").getJSONObject("inputs")
        val second = graph.getJSONObject("41").getJSONObject("inputs")
        assertEquals("UnetLoaderGGUFAdvanced", graph.getJSONObject(first.getJSONArray("model").getString(0)).getString("class_type"))
        assertEquals("40", second.getJSONArray("model").getString(0))
        assertEquals("41", graph.getJSONObject("43").getJSONObject("inputs").getJSONArray("model").getString(0))
        assertEquals("43", classNodes(graph, "QwenImage21Cache").single().getJSONObject("inputs")
            .getJSONArray("model").getString(0))
        assertEquals("qwen-style.safetensors", first.getString("lora_name"))
        assertEquals(0.65, first.getDouble("strength_model"), 0.000001)
        val sampler = classNodes(graph, "KSampler").single().getJSONObject("inputs")
        assertEquals(8, sampler.getInt("steps"))
        assertEquals(1.0, sampler.getDouble("cfg"), 0.0)
        assertEquals("euler", sampler.getString("sampler_name"))
        assertEquals("simple", sampler.getString("scheduler"))
        assertTrue(classNodes(graph, "ManualSigmas").isEmpty())
    }

    @Test
    fun qwen21TurboAllowsEitherSlotAndPassesAnySelectedLoraToComfy() {
        val graph = JSONObject(File("src/main/assets/qwen_21_create_api.json").readText())
        applyQwen21TurboGguf(graph, firstEnabled = false, secondEnabled = true,
            secondName = "qwen-style.safetensors", secondStrength = 0.7f)
        validateQwen21TurboGraph(graph)
        assertFalse(graph.has("40"))
        assertEquals("1", graph.getJSONObject("41").getJSONObject("inputs").getJSONArray("model").getString(0))

        val experimentalAdapter = JSONObject(File("src/main/assets/qwen_21_create_api.json").readText())
        applyQwen21TurboGguf(experimentalAdapter, firstEnabled = true,
            firstName = "Qwen-Image-2.1-Viggle-Turbo.safetensors")
        validateQwen21TurboGraph(experimentalAdapter)
        assertEquals("Qwen-Image-2.1-Viggle-Turbo.safetensors",
            experimentalAdapter.getJSONObject("40").getJSONObject("inputs").getString("lora_name"))
    }

    @Test
    fun qwen21MultiReferenceVariantsRouteOrderedReferencesThroughEachModelGraph() {
        val references = listOf("__comfyapp_secure_reference_1__", "__comfyapp_secure_reference_2__")
        val roles = listOf("same person's face and hair", "same person's full-body proportions and clothing")
        listOf(
            WorkflowMode.Qwen21TurboMultiReference to QWEN21_TURBO_GGUF,
            WorkflowMode.Qwen21TurboQ8MultiReference to QWEN21_TURBO_Q8_GGUF
        ).forEach { (mode, modelName) ->
            val graph = JSONObject(File("src/main/assets/qwen_21_edit_api.json").readText())
            configureQwen21MultiReferenceGraph(graph, "6", references, roles, "Generate a faithful image of this person.")
            applyQwen21TurboGguf(graph, modelName)
            validateQwen21TurboGraph(graph, modelName)
            val inputs = graph.getJSONObject("6").getJSONObject("inputs")
            assertEquals("2", inputs.getJSONArray("images.image_1").getString(0))
            assertEquals("21", inputs.getJSONArray("images.image_2").getString(0))
            assertEquals("23", inputs.getJSONArray("images.image_3").getString(0))
            assertTrue(inputs.getString("prompt").contains("<image2>: ${roles[0]}."))
            assertTrue(inputs.getString("prompt").contains("<image3>: ${roles[1]}."))
            assertEquals(8, graph.getJSONObject("8").getJSONObject("inputs").getInt("steps"))
            assertGraphLinksResolve(graph)
        }

        val pruna = JSONObject(File("src/main/assets/qwen_21_edit_api.json").readText())
        configureQwen21MultiReferenceGraph(pruna, "6", references, roles, "Generate a faithful image of this person.")
        applyQwen21FastAcceleration(pruna, alreadyPruna = false)
        assertEquals(1, classNodes(pruna, "SamplerCustom").size)
        assertTrue(pruna.getJSONObject("6").getJSONObject("inputs").getString("prompt").contains("<image3>"))
        assertGraphLinksResolve(pruna)
        assertEquals("qwen_21_edit_fast_api.json", ModelFamily.QwenImage21.workflowGraphAsset(WorkflowMode.Qwen21MultiReferenceFast))
    }

    @Test
    fun resultLoraDetailsAreFamilyScopedAndLegacyFluxMetadataIsCleaned() {
        val standard = listOf("flux-style.safetensors (0.70)")
        val qwen = listOf("qwen-image-2.1-style.safetensors (0.60)")
        assertEquals(standard,
            loraMetadataForResult(ModelFamily.Flux2Klein9B, WorkflowMode.FluxEdit, standard, qwen))
        assertEquals(qwen,
            loraMetadataForResult(ModelFamily.QwenImage21, WorkflowMode.Qwen21TurboEdit, standard, qwen))
        assertTrue(loraMetadataForResult(ModelFamily.LegacyQwen, WorkflowMode.QwenEdit, standard, qwen).isEmpty())

        val oldDetails = "Flux 2 Klein 9B\n8 steps\nLoRAs: flux-style.safetensors (0.70), qwen-image-2.1-style.safetensors (0.60)"
        assertEquals("Flux 2 Klein 9B\n8 steps\nLoRAs: flux-style.safetensors (0.70)",
            sanitizeSavedModelDetails(ModelFamily.Flux2Klein9B, oldDetails))
    }

    @Test
    fun qwen21OptionalLoraBuilderPassesAnySelectedFileNamesThrough() {
        val graph = JSONObject(File("src/main/assets/qwen_21_edit_api.json").readText())
        applyQwen21OptionalLoras(
            graph,
            firstEnabled = true,
            firstName = "Qwen-Image-Edit-2511-Lightning-8steps-V1.0-bf16.safetensors",
            firstStrength = 0.7f,
            secondEnabled = true,
            secondName = "Qwen-Image-2.1-viggle-turbo-v0.2.1-6step-lora-r128.safetensors",
            secondStrength = 0.5f
        )

        assertEquals("Qwen-Image-Edit-2511-Lightning-8steps-V1.0-bf16.safetensors",
            graph.getJSONObject("40").getJSONObject("inputs").getString("lora_name"))
        assertEquals("Qwen-Image-2.1-viggle-turbo-v0.2.1-6step-lora-r128.safetensors",
            graph.getJSONObject("41").getJSONObject("inputs").getString("lora_name"))
        assertGraphLinksResolve(graph)
    }

    @Test
    fun prunaGraphUsesInstalled21AssetsExactScheduleAndSecurePreviewOutput() {
        val graph = File("src/main/assets/qwen_21_pruna_api.json").readText()
        listOf(
            "qwen_image_2.1_int8_convrot.safetensors", "qwen3vl_8b_w4a8.safetensors",
            "qwen_image_2.1_vae_bf16.safetensors", "p_qwen_image_2.1_8step_v0.1_comfyui.safetensors",
            "\"strength_model\":1.0", "\"class_type\":\"ManualSigmas\"",
            "\"sigmas\":\"1, 0.933333333, 0.857142857, 0.769230769, 0.666666667, 0.545454545, 0.4, 0.222222222, 0\"",
            "\"sampler_name\":\"euler\"", "\"class_type\":\"SamplerCustom\"", "\"cfg\":1.0",
            "__comfyapp_secure_primary__", "\"class_type\":\"PreviewImage\""
        ).forEach { assertTrue("Pruna graph is missing $it", graph.contains(it)) }
        assertTrue(!graph.contains("SaveImage"))
        assertEquals(25, ModelFamily.QwenImage21.defaultStepsFor(WorkflowMode.Qwen21StandardCreate))
        assertEquals(8, ModelFamily.QwenImage21.defaultStepsFor(WorkflowMode.Qwen21Pruna8Step))
    }

    @Test
    fun eachQwen21WorkflowHasAnIndependentFastCatalogEntryAndGraphAsset() {
        val pairs = listOf(
            WorkflowMode.Qwen21StandardCreate to WorkflowMode.Qwen21CreateFast,
            WorkflowMode.QwenEdit to WorkflowMode.Qwen21EditFast,
            WorkflowMode.Qwen21StandardPoseTransfer to WorkflowMode.Qwen21PoseFast,
            WorkflowMode.Qwen21MultiReference to WorkflowMode.Qwen21MultiReferenceFast,
            WorkflowMode.Qwen21StandardCharacterSheet to WorkflowMode.Qwen21CharacterSheetFast,
            WorkflowMode.Qwen21StandardExpressionTransfer to WorkflowMode.Qwen21ExpressionFast,
            WorkflowMode.Qwen21StandardPhysiqueTransfer to WorkflowMode.Qwen21PhysiqueFast,
            WorkflowMode.Qwen21StandardHumanCreator to WorkflowMode.Qwen21HumanCreatorFast,
            WorkflowMode.Qwen21Pruna8Step to WorkflowMode.Qwen21Pruna8StepFast,
            WorkflowMode.Qwen21SheetDesignerV13 to WorkflowMode.Qwen21SheetDesignerV13Fast,
            WorkflowMode.Qwen21SheetDesignerV12 to WorkflowMode.Qwen21SheetDesignerV12Fast,
            WorkflowMode.Qwen21PoseStudio to WorkflowMode.Qwen21PoseStudioFast
        )
        val catalog = ModelFamily.QwenImage21.workspaceModes()
        assertEquals(32, catalog.size)
        assertTrue(WorkflowMode.Qwen21SheetDesignerV13 in catalog)
        assertTrue(WorkflowMode.Qwen21SheetDesignerV12 in catalog)
        assertTrue(WorkflowMode.Qwen21PoseStudio in catalog)
        assertEquals(25, ModelFamily.QwenImage21.defaultStepsFor(WorkflowMode.Qwen21SheetDesignerV13))
        assertEquals(25, ModelFamily.QwenImage21.defaultStepsFor(WorkflowMode.Qwen21SheetDesignerV12))
        assertEquals(25, ModelFamily.QwenImage21.defaultStepsFor(WorkflowMode.Qwen21PoseStudio))
        assertTrue(ModelFamily.QwenImage21.usesQwenOptionalLoras(WorkflowMode.Qwen21SheetDesignerV13))
        assertTrue(ModelFamily.QwenImage21.usesQwenOptionalLoras(WorkflowMode.Qwen21PoseStudio))
        pairs.forEach { (original, fast) ->
            assertTrue(original in catalog)
            assertTrue(fast in catalog)
            assertTrue(fast.isQwen21Fast())
            assertEquals(original, fast.qwen21OriginalMode())
            assertEquals(8, ModelFamily.QwenImage21.defaultStepsFor(fast))
            if (fast in listOf(WorkflowMode.Qwen21SheetDesignerV13Fast, WorkflowMode.Qwen21SheetDesignerV12Fast,
                    WorkflowMode.Qwen21PoseStudioFast)) {
                assertTrue(ModelFamily.QwenImage21.workflowLabel(fast).contains("Experimental"))
                assertTrue(ModelFamily.QwenImage21.workflowDescription(fast).contains("quality not validated"))
            } else {
                assertTrue(ModelFamily.QwenImage21.workflowLabel(fast).contains("Fast"))
            }
            assertTrue(ModelFamily.QwenImage21.workflowDescription(fast).contains("Kitchen Attention"))
            assertTrue(ModelFamily.QwenImage21.workflowGraphAsset(fast)?.let { File("src/main/assets/$it").isFile } == true)
            assertTrue(workspaceStateKey(ModelFamily.QwenImage21, original) != workspaceStateKey(ModelFamily.QwenImage21, fast))
        }
        assertFalse(WorkflowMode.Qwen21Pruna8StepFast.let { ModelFamily.QwenImage21.usesQwenOptionalLoras(it) })
        assertTrue(ModelFamily.QwenImage21.usesQwenOptionalLoras(WorkflowMode.Qwen21EditFast))
        assertTrue(ModelFamily.QwenImage21.usesQwenOptionalLoras(WorkflowMode.Qwen21TurboEdit))
    }

    @Test
    fun qwen21CharacterReplacementPromptAssignsCanvasAndAppearanceRoles() {
        val prompt = buildQwen21CharacterReplacementPrompt("Keep the blue jacket")
        assertTrue(prompt.contains("person in <image1>"))
        assertTrue(prompt.contains("person from <image2>"))
        assertTrue(prompt.startsWith("body_swap:"))
        assertTrue(prompt.contains("entire visible person"))
        assertTrue(prompt.contains("<image2>'s face, hair, body shape, proportions, clothing and accessories"))
        assertTrue(prompt.contains("exact pose, limb and hand positions"))
        assertTrue(prompt.contains("pose"))
        assertTrue(prompt.contains("clothing"))
        assertTrue(prompt.contains("framing, camera perspective, lighting, background"))
        assertTrue(prompt.contains("Keep the blue jacket"))
        assertFalse(prompt.contains("<image3>"))
        assertEquals(ModelFamily.QwenImage21, WorkflowMode.Qwen21CharacterReplacementFast.legacyModelFamily())
        assertTrue(WorkflowMode.Qwen21CharacterReplacementFast.needsPoseImage)
        assertEquals(8, WorkflowMode.Qwen21CharacterReplacementFast.defaultSteps)
    }

    @Test
    fun qwen21CharacterReplacementGraphUsesSourceCanvasAndDirectAppearanceReference() {
        val graph = JSONObject(File("src/main/assets/qwen_21_pose_api.json").readText())
        configureQwen21CharacterReplacementGraph(graph, "source.enc", "character.enc")
        val promptInputs = graph.getJSONObject("8").getJSONObject("inputs")
        assertEquals("source.enc", graph.getJSONObject("1").getJSONObject("inputs").getString("image"))
        assertEquals("character.enc", graph.getJSONObject("2").getJSONObject("inputs").getString("image"))
        assertEquals("14", promptInputs.getJSONArray("images.image_1").getString(0))
        assertEquals("15", promptInputs.getJSONArray("images.image_2").getString(0))
        assertEquals(0, promptInputs.getInt("resolution"))
        assertEquals(1.0, graph.getJSONObject("14").getJSONObject("inputs").getDouble("megapixels"), 0.001)
        assertEquals(0.59, graph.getJSONObject("15").getJSONObject("inputs").getDouble("megapixels"), 0.001)
        assertEquals("JoinImageWithAlpha", graph.getJSONObject("13").getString("class_type"))
        assertFalse(graph.has("3"))
        applyQwen21OptionalLoras(graph, true, "optional_1.safetensors", 0.4f, true, "optional_2.safetensors", 0.3f)
        val fast = applyQwen21FastAcceleration(graph, alreadyPruna = false)
        applyQwen21BodySwapLora(fast)
        val bodySwap = classNodes(fast, "LoraLoaderModelOnly").single { it.getJSONObject("inputs").optString("lora_name") == "bfs_body_swap_v1.0_qwen_2.1.safetensors" }
        assertEquals(1.0, bodySwap.getJSONObject("inputs").getDouble("strength_model"), 0.001)
        assertEquals(4, classNodes(fast, "LoraLoaderModelOnly").size)
        val attention = classNodes(fast, "ModelAttentionBackend").single()
        assertEquals("LoraLoaderModelOnly", fast.getJSONObject(attention.getJSONObject("inputs").getJSONArray("model").getString(0)).getString("class_type"))
        assertGraphLinksResolve(fast)
    }

    @Test
    fun fastGraphBuilderAddsTheVerifiedSamplerAndAttentionWithoutDanglingLinks() {
        val normalNames = listOf("qwen_21_create_api.json", "qwen_21_edit_api.json", "qwen_21_pose_api.json")
        normalNames.forEach { name ->
            val fast = applyQwen21FastAcceleration(JSONObject(File("src/main/assets/$name").readText()), alreadyPruna = false)
            assertEquals(1, classNodes(fast, "LoraLoaderModelOnly").size)
            assertEquals(1, classNodes(fast, "ModelAttentionBackend").size)
            assertEquals(1, classNodes(fast, "SamplerCustom").size)
            assertEquals("comfy kitchen attention", classNodes(fast, "ModelAttentionBackend").single().getJSONObject("inputs").getString("attention"))
            assertTrue(classNodes(fast, "ManualSigmas").single().getJSONObject("inputs").getString("sigmas").endsWith(", 0"))
            assertGraphLinksResolve(fast)
        }
        val twoLoras = JSONObject(File("src/main/assets/qwen_21_edit_api.json").readText())
        twoLoras.getJSONObject("7").getJSONObject("inputs").put("model", JSONArray().put("41").put(0))
        twoLoras.put("40", JSONObject().put("class_type", "LoraLoaderModelOnly").put("inputs", JSONObject()
            .put("model", JSONArray().put("3").put(0)).put("lora_name", "first.safetensors").put("strength_model", 0.5)))
        twoLoras.put("41", JSONObject().put("class_type", "LoraLoaderModelOnly").put("inputs", JSONObject()
            .put("model", JSONArray().put("40").put(0)).put("lora_name", "second.safetensors").put("strength_model", 0.5)))
        val loraFast = applyQwen21FastAcceleration(twoLoras, alreadyPruna = false)
        assertEquals("41", classNodes(loraFast, "LoraLoaderModelOnly").last().getJSONObject("inputs").getJSONArray("model").getString(0))
        assertEquals("42", classNodes(loraFast, "ModelAttentionBackend").single().getJSONObject("inputs").getJSONArray("model").getString(0))
        assertGraphLinksResolve(loraFast)

        val existingPruna = applyQwen21FastAcceleration(
            JSONObject(File("src/main/assets/qwen_21_pruna_api.json").readText()), alreadyPruna = true
        )
        assertEquals(1, classNodes(existingPruna, "LoraLoaderModelOnly").size)
        assertEquals(1, classNodes(existingPruna, "ModelAttentionBackend").size)
        assertEquals(1, classNodes(existingPruna, "SamplerCustom").size)
        assertGraphLinksResolve(existingPruna)
    }

    @Test
    fun selectedQwen21LorasRemainInFastModelChainBeforePrunaAndAttention() {
        val graph = JSONObject(File("src/main/assets/qwen_21_edit_api.json").readText())
        applyQwen21OptionalLoras(
            graph,
            firstEnabled = true,
            firstName = "Qwen_2.1_TheseAlpacas_V2.safetensors",
            firstStrength = 0.65f,
            secondEnabled = true,
            secondName = "bfs_body_swap_v1.0_qwen_2.1.safetensors",
            secondStrength = 0.4f
        )

        val fast = applyQwen21FastAcceleration(graph, alreadyPruna = false)
        val first = fast.getJSONObject("40").getJSONObject("inputs")
        val second = fast.getJSONObject("41").getJSONObject("inputs")
        val pruna = fast.getJSONObject("42").getJSONObject("inputs")
        val attention = fast.getJSONObject("43").getJSONObject("inputs")

        assertEquals("Qwen_2.1_TheseAlpacas_V2.safetensors", first.getString("lora_name"))
        assertEquals(0.65, first.getDouble("strength_model"), 0.001)
        assertEquals("bfs_body_swap_v1.0_qwen_2.1.safetensors", second.getString("lora_name"))
        assertEquals(0.4, second.getDouble("strength_model"), 0.001)
        assertEquals("40", second.getJSONArray("model").getString(0))
        assertEquals("41", pruna.getJSONArray("model").getString(0))
        assertEquals("42", attention.getJSONArray("model").getString(0))
        assertGraphLinksResolve(fast)
    }

    @Test
    fun checkedInFastGraphTemplatesHaveValidLinksAndNoPlaintextSaveNodes() {
        val names = listOf(
            "qwen_21_create_fast_api.json", "qwen_21_edit_fast_api.json",
            "qwen_21_pose_fast_api.json", "qwen_21_pruna_fast_api.json"
        )
        names.forEach { name ->
            val graph = JSONObject(File("src/main/assets/$name").readText())
            assertGraphLinksResolve(graph)
            assertEquals(1, classNodes(graph, "ModelAttentionBackend").size)
            assertEquals("comfy kitchen attention", classNodes(graph, "ModelAttentionBackend").single()
                .getJSONObject("inputs").getString("attention"))
            assertEquals(1, classNodes(graph, "SamplerCustom").size)
            assertEquals(1, classNodes(graph, "PreviewImage").size)
            assertTrue(!graph.toString().contains("SaveImage"))
            assertTrue(graph.toString().contains("qwen_image_2.1_int8_convrot.safetensors"))
        }
    }

    private fun classNodes(graph: JSONObject, type: String): List<JSONObject> =
        graph.keys().asSequence().mapNotNull(graph::optJSONObject).filter { it.optString("class_type") == type }.toList()

    private fun assertGraphLinksResolve(graph: JSONObject) {
        val ids = graph.keys().asSequence().toSet()
        fun visit(value: Any?) {
            when (value) {
                is JSONArray -> {
                    if (value.length() == 2 && value.opt(0) is String && value.opt(1) is Number) {
                        assertTrue("Dangling link to ${value.optString(0)}", value.optString(0) in ids)
                    } else repeat(value.length()) { visit(value.opt(it)) }
                }
                is JSONObject -> value.keys().forEach { visit(value.opt(it)) }
            }
        }
        visit(graph)
    }
}
