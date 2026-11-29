package com.skb8.vivotool.settings

import java.util.Locale

/** Safety tier shown on each camera feature card. */
enum class FeatureSafety {
    SAFE,
    HARDWARE,
    INTERNAL
}

/** Human-readable explanation and safety classification for a camera flag. */
data class FeatureInfo(
    val summary: String,
    val safety: FeatureSafety,
    val curated: Boolean
)

/**
 * Curated plain-English dictionary + automatic camelCase/snake_case fallback
 * explainer for Vivo / iQOO camera FeatureConfig and FeatureManager flags.
 */
object CameraFeatureInfo {

    private val curatedByLower: Map<String, FeatureInfo> = buildMap {
        fun add(name: String, safety: FeatureSafety, summary: String) {
            put(name.lowercase(Locale.ROOT), FeatureInfo(summary, safety, curated = true))
        }

        add("getVideoBitrateSupport", FeatureSafety.HARDWARE, "Queries whether higher video recording bitrates are allowed for sharper, less-compressed 1080p/4K video.")
        add("hasEISConfigWithModule", FeatureSafety.INTERNAL, "Checks whether per-lens EIS distortion calibration tables exist for the active sensor module.")
        add("isAiVoiceSupportZoomap", FeatureSafety.SAFE, "Allows Jovi voice assistant to control camera zoom levels hands-free (OriginOS China feature).")
        add("isAiVoiceSupportPortraitPose", FeatureSafety.SAFE, "Enables voice-guided posing prompts and framing overlays inside Portrait mode.")
        add("isAiVoiceSupportSeason", FeatureSafety.SAFE, "Enables seasonal/holiday voice-triggered camera filters and overlays (OriginOS China feature).")
        add("isAiVoiceSupportSeasonConfig", FeatureSafety.SAFE, "Loads dynamic configuration rules determining which seasonal voice camera effects are active.")
        add("isAiVoiceSupportShot2shot", FeatureSafety.SAFE, "Enables voice-controlled interval or burst shooting triggers.")
        add("isAiVisionSupportServerConfig", FeatureSafety.INTERNAL, "Lets Vivo's AI Vision engine pull cloud configuration rules from Vivo servers.")
        add("isAiVisionSupportShot2shot", FeatureSafety.SAFE, "Unlocks AI Shot-to-Shot framing assistant, which overlays pose/composition guides from a reference photo.")
        add("isCameraSensor2", FeatureSafety.INTERNAL, "Internal HAL check for Vivo's V2 camera sensor driver path; leave default to avoid crashes.")
        add("isCameraServer3", FeatureSafety.INTERNAL, "Controls Vivo's V3 background camera service architecture; overriding can prevent the camera from opening.")
        add("isCameraSupport3A5", FeatureSafety.INTERNAL, "Enables Version 3.5 of the hardware 3A engine (Auto Exposure, Auto Focus, Auto White Balance).")
        add("isCameraSupportLN2", FeatureSafety.INTERNAL, "Internal ISP check for Vivo's LN2 low-light multi-frame denoising pipeline; forcing unsupported paths causes black screens.")
        add("isChangeMenuForAutoAI", FeatureSafety.SAFE, "Places the AI Scene Enhancement toggle in the top quick-settings bar instead of inside Settings.")
        add("isChangeMicroFovAutoUI", FeatureSafety.SAFE, "Shows the automatic Macro switcher icon in the viewfinder when moving close to a subject.")
        add("isEISConfigVersionHasModule", FeatureSafety.INTERNAL, "Verifies that the loaded EIS calibration config version matches the physical camera module ID.")
        add("isExpandSoftRealForFrontNormal", FeatureSafety.SAFE, "Extends subtle Soft/Natural skin-smoothing beauty processing to standard front-camera Photo mode.")
        add("isExportGetWeatherFromServer", FeatureSafety.SAFE, "Allows export/non-China builds to fetch live weather and AQI data for the Weather Watermark.")
        add("isHigherRearSelfieV1", FeatureSafety.SAFE, "Enables high-resolution rear-camera selfie handling.")
        add("isHighResolutionPicV1", FeatureSafety.SAFE, "Enables the Version 1 full-sensor high-resolution (50MP) still-photo capture mode.")
        add("isIgnoreWNR", FeatureSafety.INTERNAL, "Bypasses Wavelet Noise Reduction (WNR) in the ISP pipeline; forcing true causes heavy grain.")
        add("isNewPortraitLight", FeatureSafety.SAFE, "Unlocks newer studio portrait lighting effects (Rim Light, Rainbow, Natural Studio fill).")
        add("isOnlySupportP010Format", FeatureSafety.INTERNAL, "Restricts 10-bit HDR video capture strictly to the P010 YUV pixel format for hardware encoders.")
        add("isPhotoStyleSupportLivePhoto", FeatureSafety.SAFE, "Allows Live Photo (motion photo) capture to stay enabled even when color filters or Film/ZEISS styles are active.")
        add("isPlatformSupportOIS", FeatureSafety.HARDWARE, "Tells the Camera app that the chipset and primary lens support hardware Optical Image Stabilization (OIS).")
        add("isPlatformSupportVideoHdrPlus", FeatureSafety.HARDWARE, "Enables 10-bit HDR10+ high-dynamic-range video recording on supported chipsets.")
        add("isPlatformSupportYUVLLCapabilities", FeatureSafety.INTERNAL, "Queries whether the platform HAL supports low-latency YUV streams for zero-shutter-lag previews.")
        add("isPortraitAISceneOpenForLightEffect", FeatureSafety.SAFE, "Keeps AI Scene Recognition active alongside Portrait studio lighting effects.")
        add("isPortraitMirrorAppControlChange", FeatureSafety.SAFE, "Lets the Camera app UI directly control whether front-camera portrait selfies save mirrored.")
        add("isPrivacyPermissionUpgrade", FeatureSafety.INTERNAL, "Enables updated Android/OriginOS runtime privacy permission handling for camera, mic, and location.")
        add("isRefocusAllModels", FeatureSafety.SAFE, "Allows post-capture bokeh focus and aperture editing in Vivo Album across all focal lengths (1x, 2x, etc.).")
        add("isSingleBlurNeedVmRelighting", FeatureSafety.SAFE, "Enables virtual relighting calculations during single-camera software bokeh without a depth sensor.")
        add("isSpatialCameraV2", FeatureSafety.SAFE, "Enables V2 Spatial Photo / 3D depth-capture processing for compatible XR/spatial viewers.")
        add("isSupport3DLight", FeatureSafety.SAFE, "Unlocks 3D facial mesh lighting effects in Portrait mode that track face angle in real time.")
        add("isSupport3rd60AF", FeatureSafety.SAFE, "Exposes 60fps video recording with continuous Autofocus (AF) to third-party apps (GCam, MotionCam).")
        add("isSupport_AlgorithmAbility", FeatureSafety.INTERNAL, "Master capability query used by Vivo's native C++ libraries to check compiled post-processing algorithms.")
        add("isSupport_Detect_AIHDR", FeatureSafety.INTERNAL, "Enables automatic AI backlighting detection to trigger multi-frame HDR stacking.")
        add("isSupport_Detect_FAST_SHUTTER", FeatureSafety.SAFE, "Automatically detects fast-moving subjects (pets, kids, sports) and prioritizes faster shutter speeds.")
        add("isSupport_Detect_RAWHDR", FeatureSafety.INTERNAL, "Enables multi-frame HDR merging directly in the uncompressed RAW/Bayer domain before JPEG encoding.")
        add("isSupport_PREVIEW_DEFOGGING", FeatureSafety.SAFE, "Applies real-time haze and fog contrast clearing directly inside the live viewfinder preview.")
        add("isSupport_VIVO_CAPTURE_BEST_MOMENT", FeatureSafety.SAFE, "Enables Zero-Shutter-Lag burst selection, automatically picking the sharpest frame with open eyes.")
        add("isSupport_VIVO_CAPTURE_DOCUMENT_PACK", FeatureSafety.SAFE, "Unlocks the built-in Document Scanner bundle (auto-edge cropping, straightening, shadow removal).")
        add("isSupport_VIVO_CAPTURE_PIXEL_SHIFT", FeatureSafety.HARDWARE, "Enables multi-frame sub-pixel shifting to boost fine detail in high-resolution or zoomed photos.")
        add("isSupportAdvancedVideoAudioParam", FeatureSafety.SAFE, "Unlocks advanced video mic tuning (directional audio zoom, wind-noise reduction, multi-mic gain).")
        add("isSupportAdvanceRemosaic", FeatureSafety.HARDWARE, "Enables enhanced pixel-remosaicing on 50MP sensors to reconstruct sharper fine detail in high-res mode.")
        add("isSupportAIAEAlgo", FeatureSafety.INTERNAL, "Enables AI Auto Exposure (AE) metering that adjusts brightness based on scene/subject detection.")
        add("isSupportAIComposition", FeatureSafety.SAFE, "Displays AI framing guides and horizon-leveling overlays in the viewfinder to align subjects.")
        add("isSupportAIDetectAWB", FeatureSafety.INTERNAL, "Enables AI Auto White Balance (AWB) to keep skin tones neutral under mixed lighting.")
        add("isSupportAiFoodByTag", FeatureSafety.SAFE, "Automatically detects food dishes via AI scene tags and boosts color warmth and saturation.")
        add("isSupportAiLut", FeatureSafety.SAFE, "Unlocks AI-generated or custom 3D LUT color-grading presets inside the Camera app.")
        add("isSupportAIVision", FeatureSafety.INTERNAL, "Master toggle for Vivo's on-device AI Vision scene and object recognition engine.")
        add("isSupportAIVisionInit", FeatureSafety.INTERNAL, "Controls whether the AI Vision neural model initializes immediately when the Camera app starts.")
        add("isSupportArPlanetarium", FeatureSafety.SAFE, "Unlocks AR star-map and constellation overlays when pointing the camera at the night sky.")
        add("isSupportAudioFocus", FeatureSafety.SAFE, "Enables directional Audio Zoom so microphones focus pickup toward the subject you zoom in on.")
        add("isSupportAudioRecordInputOption", FeatureSafety.SAFE, "Adds a selector inside Video settings to switch between internal mics and an external wired/Bluetooth mic.")
        add("isSupportBeautyHair", FeatureSafety.SAFE, "Adds hairline, hair volume, and hair-smoothing sliders inside the Face Beauty retouching menu.")
        add("isSupportBeautyMoleRemoval", FeatureSafety.SAFE, "Unlocks automatic or tap-to-remove blemish/mole retouching in Portrait and Beauty modes.")
        add("isSupportBeautyStyle", FeatureSafety.SAFE, "Enables one-tap preset makeup and facial retouching styles (Natural, Fresh, Classic).")
        add("isSupportBitEffectModifierByTag", FeatureSafety.SAFE, "Enables the intensity slider on individual color filters and effects tagged in the camera UI.")
        add("isSupportC2PA", FeatureSafety.SAFE, "Embeds C2PA cryptographic Content Credentials metadata into photos to verify authentic capture.")
        add("isSupportCaptureAbortInExtremeNight", FeatureSafety.SAFE, "Lets you tap the shutter early during long Extreme Night exposures to stop early and save a partial shot.")
        add("isSupportCloudyMagic", FeatureSafety.SAFE, "Unlocks AI sky-replacement filters (turns overcast skies into blue sky, sunset, or starry night).")
        add("isSupportColorMergeStyle", FeatureSafety.SAFE, "Enables dual-tone color-merging filter presets in Photo and Portrait modes.")
        add("isSupportCustomBeauty", FeatureSafety.SAFE, "Unlocks individual manual face sliders (smooth, tone, slim face, eyes) instead of one master slider.")
        add("isSupportCustomBeautyBody", FeatureSafety.SAFE, "Adds full-body proportion sliders (slimming, leg lengthening, head size) in beauty settings.")
        add("isSupportDetect_VIVO_SUPER_NS", FeatureSafety.INTERNAL, "Enables Vivo's Super Night Scene (SUPER_NS) automatic low-light detector for multi-frame stacking.")
        add("isSupportDisableOis", FeatureSafety.SAFE, "Exposes a toggle to manually turn off Optical Image Stabilization (useful on tripods or magnetic mounts).")
        add("isSupportDisplayC", FeatureSafety.INTERNAL, "Enables low-level Display-C color/preview synchronization between the ISP and display.")
        add("isSupportDocRectifyMode", FeatureSafety.SAFE, "Unlocks automatic perspective straightening in Document mode so angled pages look flat.")
        add("isSupportDocumentDemoire", FeatureSafety.SAFE, "Removes rainbow wavy interference patterns (moire) when photographing monitors or TV screens.")
        add("isSupportDocumentV3", FeatureSafety.SAFE, "Enables the Version 3 Document Scanner algorithm (faster edge detection, shadow removal, text sharpening).")
        add("isSupportDollyZoom", FeatureSafety.SAFE, "Unlocks the cinematic Dolly Zoom (Vertigo effect) video template.")
        add("isSupportEffectAdjuster", FeatureSafety.INTERNAL, "Enables real-time parameter sliders to adjust contrast, saturation, and sharpness inside camera styles.")
        add("isSupportEIS", FeatureSafety.HARDWARE, "Master switch for Electronic Image Stabilization (gyro-assisted digital stabilization) in Video mode.")
        add("isSupportEyeAF", FeatureSafety.SAFE, "Enables continuous Eye Autofocus so the lens locks onto and tracks a subject's eye as they move.")
        add("isSupportEyeDetection", FeatureSafety.SAFE, "Enables eye-landmark detection in the viewfinder (draws the tracking box directly over the eye).")
        add("isSupportFaceDistortion", FeatureSafety.SAFE, "Applies wide-angle lens geometry correction to prevent faces near group photo edges from stretching.")
        add("isSupportFilmStyle", FeatureSafety.SAFE, "Unlocks vintage analog film color profiles and grain presets.")
        add("isSupportFishEyeLens", FeatureSafety.SAFE, "Unlocks a simulated ultra-wide curved Fisheye lens distortion mode.")
        add("isSupportFlashPortraitAlgo", FeatureSafety.SAFE, "Uses multi-frame flash portrait blending to balance harsh flash on faces with dark backgrounds.")
        add("isSupportFocusMicroFov", FeatureSafety.HARDWARE, "Adjusts field-of-view cropping during close-up focus transitions near minimum focus distance.")
        add("isSupportFrontAutoFocus", FeatureSafety.HARDWARE, "Enables autofocus on the selfie camera (only works with a physical AF motor; revert on fixed-focus front cams).")
        add("isSupportFrontDefQCOME", FeatureSafety.INTERNAL, "Applies Qualcomm-specific front-camera default exposure and ISP tuning parameters.")
        add("isSupportFrontEis", FeatureSafety.SAFE, "Enables Electronic Image Stabilization for front-camera selfie video recording.")
        add("isSupportFrontFlashColorTemperature", FeatureSafety.SAFE, "Lets you adjust screen fill-light warmth (Cool / Neutral / Warm) during dark selfies.")
        add("isSupportFrontVideo2PassMCNR", FeatureSafety.INTERNAL, "Runs two-pass Motion-Compensated Noise Reduction (MCNR) on front-camera video for low-light grain.")
        add("isSupportFrontVideoScreenFlash", FeatureSafety.SAFE, "Lights up the display as a continuous soft fill light while recording front-camera video in the dark.")
        add("isSupportFusion", FeatureSafety.INTERNAL, "Enables multi-sensor image fusion (blending main and ultrawide lenses to sharpen center detail on zoom).")
        add("isSupportHalVideoMirror", FeatureSafety.SAFE, "Mirrors front-camera video at the HAL layer so saved files match the live selfie preview.")
        add("isSupportHDCapture", FeatureSafety.SAFE, "Unlocks full native sensor resolution capture (full 50MP mode instead of pixel-binned 12.5MP).")
        add("isSupportLongTouchLockAEAF", FeatureSafety.SAFE, "Lets you press and hold anywhere on the viewfinder to lock both Auto Exposure and Auto Focus.")
        add("isSupportMAAEV2", FeatureSafety.INTERNAL, "Enables Version 2 of Vivo's Multi-Area Auto Exposure algorithm for highlight protection.")
        add("isSupportMainMicroFov", FeatureSafety.SAFE, "Uses the main rear sensor's close-up crop and focus range to simulate Super Macro without a macro lens.")
        add("isSupportMEMC", FeatureSafety.HARDWARE, "Enables Motion Estimation, Motion Compensation (frame interpolation) for smoother video playback/capture.")
        add("isSupportMicroCameraFov", FeatureSafety.HARDWARE, "Enables field-of-view calibration for a dedicated physical macro camera module.")
        add("isSupportMicroFood", FeatureSafety.SAFE, "Combines close-up macro framing with warm food color optimization for close-range food shots.")
        add("isSupportMicroFov", FeatureSafety.SAFE, "Master switch for close-up macro field-of-view cropping across supported lenses.")
        add("isSupportMotionCloseup", FeatureSafety.SAFE, "Automatically tracks and crops in on a moving subject to generate a stabilized close-up video clip.")
        add("isSupportMotionTracking", FeatureSafety.SAFE, "Enables tap-to-track subject locking in Photo and Video modes so focus follows moving objects.")
        add("isSupportMoviePortrait", FeatureSafety.SAFE, "Master toggle for cinematic real-time background blur (bokeh) during video recording.")
        add("isSupportMoviePortraitMTKV3", FeatureSafety.HARDWARE, "V3 cinematic video bokeh pipeline built for MediaTek Dimensity ISPs (do not enable on Snapdragon).")
        add("isSupportMoviePortraitNoPostEdit", FeatureSafety.SAFE, "Locks video bokeh blur strength at capture time (disables aperture editing later in Album).")
        add("isSupportMoviePortraitNoPostEditMTK", FeatureSafety.HARDWARE, "Disables post-recording video bokeh editing specifically on MediaTek devices.")
        add("isSupportMoviePortraitNoPostEditQcom", FeatureSafety.HARDWARE, "Disables post-recording video bokeh editing specifically on Qualcomm Snapdragon devices.")
        add("isSupportMoviePortraitQcomV", FeatureSafety.HARDWARE, "Enables cinematic real-time video bokeh pipeline built for Qualcomm Snapdragon ISPs.")
        add("isSupportMoviePortraitV3", FeatureSafety.SAFE, "Enables Version 3 of Vivo's cinematic video bokeh algorithm with cleaner hair and edge separation.")
        add("isSupportMultiExposureSketch", FeatureSafety.SAFE, "Unlocks artistic double-exposure blending and pencil-sketch camera shooting modes.")
        add("isSupportNewPortraitEis", FeatureSafety.SAFE, "Enables updated Electronic Image Stabilization tuned specifically for Portrait video recording.")
        add("isSupportNewRecordingSwitch", FeatureSafety.INTERNAL, "Uses Vivo's newer recording state-machine when starting, pausing, or stopping video capture.")
        add("isSupportNiceMagic", FeatureSafety.INTERNAL, "Enables Vivo's NICE (Natural Image Clarity Engine) post-processing pipeline for texture and detail.")
        add("isSupportNiceMainCameraOwl", FeatureSafety.INTERNAL, "Enables the NICE Owl extreme-low-light denoising algorithm on the primary rear camera.")
        add("isSupportNiceYUVStreamer", FeatureSafety.INTERNAL, "Routes raw YUV camera frames through the NICE image-enhancement streamer before encoding.")
        add("isSupportNightAndVIF", FeatureSafety.SAFE, "Combines Night mode multi-frame stacking with Vivo Image Fusion (VIF) for sharper low-light detail.")
        add("isSupportNightCaptureDelay", FeatureSafety.SAFE, "Displays the live hold-still countdown timer during multi-second Night mode exposures.")
        add("isSupportNightSkyEnhance", FeatureSafety.SAFE, "Boosts star visibility and deepens sky contrast when shooting night landscapes.")
        add("isSupportNightStyle", FeatureSafety.SAFE, "Unlocks color filter presets inside Night mode (Black & Gold, Cyberpunk, Blue Ice).")
        add("isSupportNV21Format", FeatureSafety.INTERNAL, "Enables legacy NV21 raw YUV frame buffer output for older processing algorithms.")
        add("isSupportObjectTrackForAF", FeatureSafety.SAFE, "Links object-tracking boxes directly to the autofocus motor so focus stays locked on moving subjects.")
        add("isSupportOnlyYUVStreamer", FeatureSafety.INTERNAL, "Forces the camera pipeline to stream purely in YUV format (disabling parallel RAW/opaque streams).")
        add("isSupportPalm", FeatureSafety.SAFE, "Enables open-palm hand gesture detection to trigger a 3-second selfie countdown timer automatically.")
        add("isSupportPanCapture", FeatureSafety.SAFE, "Unlocks motion-panning mode, keeping a moving subject sharp while streaking the background.")
        add("isSupportPartyPortrait", FeatureSafety.SAFE, "Unlocks low-light party portrait mode (slow shutter + flash light trails for creative night portraits).")
        add("isSupportPhotoEis", FeatureSafety.SAFE, "Uses gyro stabilization and a slight crop to reduce hand-shake blur in standard Photo mode.")
        add("isSupportPlatformEis", FeatureSafety.HARDWARE, "Delegates video stabilization directly to the chipset's hardware ISP for smoother, lower-power video.")
        add("isSupportPortraitAiShape", FeatureSafety.SAFE, "Unlocks AI body-shaping and facial-proportion tools inside Portrait mode.")
        add("isSupportPortraitBokehDefaultOffByPass", FeatureSafety.SAFE, "Keeps background blur turned off by default when opening Portrait mode instead of auto-enabling bokeh.")
        add("isSupportPortraitEffect", FeatureSafety.SAFE, "Master toggle for Portrait lighting effects and simulated lens blur styles.")
        add("isSupportPortraitModeBlurLevel", FeatureSafety.SAFE, "Enables the adjustable virtual aperture (f/0.95 to f/16) blur-strength slider in Portrait mode.")
        add("isSupportPortraitPanCapture", FeatureSafety.SAFE, "Unlocks motion-panning background blur specifically inside Portrait mode.")
        add("isSupportPortraitZeiss", FeatureSafety.SAFE, "Unlocks ZEISS Portrait bokeh flare styles (Biotar, Sonnar, Planar, Distagon, Cinematic).")
        add("isSupportPreviewHDR", FeatureSafety.SAFE, "Renders real-time HDR highlight and shadow tone mapping directly in the live viewfinder.")
        add("isSupportPreviewNightNR", FeatureSafety.SAFE, "Applies real-time noise reduction to the live viewfinder preview in dark environments.")
        add("isSupportQcomSuperEis", FeatureSafety.HARDWARE, "Enables Qualcomm Snapdragon's high-crop Ultra Steady / Super EIS video stabilization mode.")
        add("isSupportRawExtremeNight", FeatureSafety.HARDWARE, "Captures and stacks uncompressed RAW frames in near-total darkness for cleaner shadow recovery.")
        add("isSupportRemosaicAIEnhance", FeatureSafety.HARDWARE, "Runs AI detail-reconstruction on remosaiced high-resolution (50MP) photos to reduce artifacts.")
        add("isSupportRoi", FeatureSafety.INTERNAL, "Enables Region-of-Interest (ROI) priority encoding so faces or tapped areas get higher sharpness/bitrate.")
        add("isSupportSatBokeh", FeatureSafety.HARDWARE, "Enables Smooth-Alignment-Technology (SAT) seamless lens transitions when zooming in Portrait mode.")
        add("isSupportSatPip", FeatureSafety.SAFE, "Displays the small Picture-in-Picture (PiP) telephoto framing box when zooming past 15x-20x.")
        add("isSupportSensorEarlyInit", FeatureSafety.INTERNAL, "Powers on and initializes the camera sensor earlier during app launch to speed up startup.")
        add("isSupportSetHidZoom", FeatureSafety.SAFE, "Enables hardware-level HID zoom step presets in the viewfinder zoom wheel.")
        add("isSupportSingleBlurJPEGPack", FeatureSafety.INTERNAL, "Embeds depth-map and original unblurred data inside one JPEG so bokeh can be edited later in Album.")
        add("isSupportSingleQcomEis", FeatureSafety.HARDWARE, "Enables single-stream Qualcomm EIS for standard (non-dual-camera) video recording.")
        add("isSupportStageVideoAudioParam", FeatureSafety.SAFE, "Unlocks concert/stage audio recording presets that prevent loud music from clipping the mics.")
        add("isSupportStarrySkyPortrait", FeatureSafety.SAFE, "Unlocks AI starry-sky background replacement/blending in night Portrait mode.")
        add("isSupportStopMediaBeforeStopRecordInMTK", FeatureSafety.INTERNAL, "MediaTek workaround that stops the media muxer before closing the camera session (skip on Snapdragon).")
        add("isSupportSuperMoonEis", FeatureSafety.SAFE, "Applies heavy digital viewfinder stabilization at extreme zoom (30x+) to help frame the moon.")
        add("isSupportSwapVsync", FeatureSafety.INTERNAL, "Adjusts display VSync frame-swapping timing in the viewfinder to reduce preview tearing.")
        add("isSupportSwitchInVideoRecording", FeatureSafety.SAFE, "Allows switching seamlessly between ultrawide (0.6x) and main (1x) lenses while actively recording video.")
        add("isSupportTelescope", FeatureSafety.SAFE, "Unlocks a high-magnification Telescope / Monocular zoom viewing mode in the camera UI.")
        add("isSupportTexturedPortrait", FeatureSafety.SAFE, "Unlocks high-contrast monochrome and film-textured Portrait presets.")
        add("isSupportTrackCapacity", FeatureSafety.INTERNAL, "Sets the maximum number of simultaneous subjects/faces the autofocus tracker can monitor.")
        add("isSupportTwoPass", FeatureSafety.INTERNAL, "Enables two-pass image processing (fast shutter capture first, background multi-frame HDR/denoise second).")
        add("isSupportVideoBlur", FeatureSafety.SAFE, "Unlocks real-time background blur in standard Video mode.")
        add("isSupportVideoEncoder", FeatureSafety.INTERNAL, "Controls hardware video encoder selection/configuration (H.264 / HEVC) in the Camera HAL.")
        add("isSupportVideoSuperAIHD", FeatureSafety.SAFE, "Applies AI upscaling and edge sharpening to recorded videos.")
        add("isSupportVsyncRender", FeatureSafety.INTERNAL, "Synchronizes viewfinder frame rendering with the display refresh rate (VSync) for smooth preview.")
        add("isSupportWeatherAndAirInfo", FeatureSafety.SAFE, "Allows the camera watermark to pull and print live local weather and Air Quality Index (AQI).")
        add("isSupportWeatherTuning", FeatureSafety.SAFE, "Adjusts exposure and color temperature curves automatically based on detected weather conditions.")
        add("isSupportZoomFeature", FeatureSafety.SAFE, "Master switch for enhanced zoom UI controls and multi-focal-length quick toggles.")
        add("isUnSupportElsAndSupportOis", FeatureSafety.HARDWARE, "Forces strict hardware Optical Image Stabilization (OIS) while disabling Electronic Stabilization (EIS) cropping.")
        add("isUnSupportEisAndSupportOis", FeatureSafety.HARDWARE, "Forces strict hardware Optical Image Stabilization (OIS) while disabling Electronic Stabilization (EIS) cropping.")
        add("isZEISSBlurLight", FeatureSafety.SAFE, "Renders signature ZEISS oval/swirly out-of-focus light flares (bokeh balls) in Portrait mode.")
        add("isSupportZeissColor", FeatureSafety.SAFE, "Enables the ZEISS Natural Color (T*) toggle in Photo mode. Pairs with isSupportColorfulButton=false.")
        add("isSupportColorfulButton", FeatureSafety.SAFE, "Controls Vivo's stock Vivid/Colorful style button; disable this when enabling ZEISS Natural Color (T*).")
        add("isSupportPortraitFormulaConfig", FeatureSafety.SAFE, "Unlocks ZEISS portrait lens formulas (Biotar, Distagon, Planar, Sonnar, B-Speed) in Portrait mode.")
        add("isCameraSignedByZeiss", FeatureSafety.SAFE, "Marks the camera as ZEISS co-engineered, unlocking ZEISS branding, frame watermarks, and T* styles.")
        add("isSupportWatermarkBorder", FeatureSafety.SAFE, "Enables the gallery-style framed border watermark with focal length, aperture, ISO, and branding.")
        add("isSupportZeissWatermark", FeatureSafety.SAFE, "Adds the ZEISS logo option inside the camera Watermark settings menu.")
        add("isSupportHumanistic", FeatureSafety.SAFE, "Unlocks Vivo's Street / Humanistic Photography camera mode with quick focal lengths and film presets.")
        add("isSupportStreetMode", FeatureSafety.SAFE, "Unlocks Street Photography mode (fast shutter presets, manual focus peaking, B&W/vintage LUTs).")
        add("isSupportSnapshot", FeatureSafety.SAFE, "Enables high-speed Snapshot mode optimized for freezing fast motion with minimal shutter lag.")
        add("isSupportSuperRaw", FeatureSafety.HARDWARE, "Enables multi-frame SuperRAW (14-bit DNG) capture in Pro mode for maximum editing latitude.")
        add("isSupportRaw", FeatureSafety.HARDWARE, "Enables uncompressed DNG RAW photo capture in Pro mode.")
        add("isSupportProRaw", FeatureSafety.HARDWARE, "Enables computational RAW capture inside Pro mode.")
        add("isSupportLogVideo", FeatureSafety.HARDWARE, "Unlocks flat LOG video recording in Pro Video mode for manual color grading with LUTs.")
        add("isSupportVideoLog", FeatureSafety.HARDWARE, "Unlocks flat LOG video profile in Video / Pro Video mode for post-production grading.")
        add("isSupport10BitVideo", FeatureSafety.HARDWARE, "Enables 10-bit color depth video capture for smoother gradients and wider dynamic range.")
        add("isSupportHdr10Video", FeatureSafety.HARDWARE, "Enables 10-bit HDR10 / HDR10+ video recording on supported sensors and encoders.")
        add("isSupportDolbyVision", FeatureSafety.HARDWARE, "Unlocks Dolby Vision HDR video recording (requires firmware Dolby library + ISP support).")
        add("isSupport4K60Fps", FeatureSafety.HARDWARE, "Unlocks 4K 60fps video recording option in Video resolution settings.")
        add("isSupport4K120Fps", FeatureSafety.HARDWARE, "Unlocks 4K 120fps slow-motion/high-framerate video (requires sensor high-speed readout support).")
        add("isSupport8KVideo", FeatureSafety.HARDWARE, "Unlocks 8K video recording (only works on sensors >=33MP with Snapdragon 8K encoder support).")
        add("isSupportLivePhoto", FeatureSafety.SAFE, "Unlocks Live Photo (short motion clip + sound captured around every still photo).")
        add("isSupportSuperMacro", FeatureSafety.SAFE, "Unlocks Super Macro close-up shooting mode in the camera UI.")
        add("isSupportTeleMacro", FeatureSafety.HARDWARE, "Unlocks Telephoto Macro mode (requires a physical floating-focus telephoto lens).")
        add("isSupportSuperMoon", FeatureSafety.SAFE, "Unlocks Super Moon extreme-zoom shooting mode with moon detail enhancement.")
        add("isSupportAstro", FeatureSafety.SAFE, "Unlocks handheld/tripod Astrophotography starry-sky long-exposure mode.")
        add("isSupportStarrySky", FeatureSafety.SAFE, "Unlocks Starry Sky long-exposure mode for capturing night skies and star trails.")
        add("isSupportSuperNight", FeatureSafety.SAFE, "Unlocks Super Night multi-frame low-light photography mode.")
        add("isSupportDualView", FeatureSafety.SAFE, "Unlocks Dual-View Video mode (records front and rear cameras simultaneously).")
        add("isSupportDualViewVideo", FeatureSafety.SAFE, "Unlocks Dual-View Video recording (front + rear split screen or PiP).")
        add("isSupportHorizonLock", FeatureSafety.HARDWARE, "Unlocks 360-degree Horizon Leveling video stabilization (requires firmware algorithm support).")
        add("isSupportHorizonEis", FeatureSafety.HARDWARE, "Unlocks Horizon Stabilization mode in the video steady menu.")
        add("isSupportShutterMute", FeatureSafety.SAFE, "Shows the Camera Shutter Sound toggle so you can mute the shutter click in all regions.")
        add("isSupportMuteShutter", FeatureSafety.SAFE, "Allows disabling the camera shutter sound inside Camera settings.")
        add("isSupportStageMode", FeatureSafety.SAFE, "Unlocks Stage / Concert mode tuned for bright stage spotlights and high-zoom performances.")
        add("isSupportFoodMode", FeatureSafety.SAFE, "Unlocks dedicated Food shooting mode with warm color balance and shallow blur.")
        add("isSupportDocumentMode", FeatureSafety.SAFE, "Unlocks dedicated Document / Scan shooting mode with auto-straightening.")
        add("isSupportHighPixel", FeatureSafety.SAFE, "Unlocks full-resolution High Pixel (50MP+) shooting mode.")
        add("isSupportLongExposure", FeatureSafety.SAFE, "Unlocks Long Exposure presets (Waterfalls, Light Trails, Star Trails, Crowd Removal).")
        add("isSupportSlowShutter", FeatureSafety.SAFE, "Unlocks Slow Shutter / Long Exposure creative shooting modes.")
        add("isSupportTimeLapse", FeatureSafety.SAFE, "Unlocks Time-Lapse video mode with adjustable speed/interval controls.")
        add("isSupportSlowMotion", FeatureSafety.HARDWARE, "Unlocks high-framerate Slow Motion video capture.")
        add("isSupportProMode", FeatureSafety.SAFE, "Unlocks Pro / Manual mode (ISO, shutter speed, EV, manual focus, white balance).")
        add("isSupportProVideo", FeatureSafety.SAFE, "Unlocks Pro Video mode with manual exposure, focus peaking, audio meters, and bitrate controls.")
        add("isSupportFocusPeaking", FeatureSafety.SAFE, "Highlights in-focus edges in Pro photo/video mode to make manual focusing easier.")
        add("isSupportHistogram", FeatureSafety.SAFE, "Displays a live exposure histogram graph in Pro mode.")
        add("isSupportZebra", FeatureSafety.SAFE, "Displays zebra stripe overlays on overexposed highlights in Pro Video mode.")
        add("isSupportLutImport", FeatureSafety.SAFE, "Allows importing custom .cube LUT color profiles for LOG video preview and recording.")
        add("isSupportAiEraser", FeatureSafety.SAFE, "Enables AI object/passerby removal integration with the Vivo Album editor.")
        add("isSupportUltraSteady", FeatureSafety.HARDWARE, "Enables Ultra Steady high-crop video stabilization mode.")
        add("isSupportUltraWideNight", FeatureSafety.HARDWARE, "Allows Night mode multi-frame stacking on the ultrawide (0.6x) lens.")
        add("isSupportFrontNight", FeatureSafety.SAFE, "Allows Night mode multi-frame capture on the front selfie camera.")
        add("isSupportPortraitNight", FeatureSafety.SAFE, "Enables dedicated Night Portrait mode with low-light bokeh stacking.")
        add("isSupportPortraitVideo", FeatureSafety.SAFE, "Enables real-time background blur inside Video mode.")
        add("isSupportZeissCinematic", FeatureSafety.SAFE, "Unlocks ZEISS Cinematic anamorphic-aspect (2.39:1) bokeh and flare video/portrait style.")
        add("isSupportZeissLandscape", FeatureSafety.SAFE, "Unlocks ZEISS Landscape & Architecture mode (perspective correction and natural contrast).")
        add("isSupportVintageFilm", FeatureSafety.SAFE, "Unlocks Vintage / Retro Film camera presets and classic film borders.")
        add("isSupportFourSeasonsPortrait", FeatureSafety.SAFE, "Unlocks AI Four Seasons Portrait style filters (Spring, Summer, Autumn, Winter).")
        add("isSupportNegativeFilm", FeatureSafety.SAFE, "Unlocks Classic Negative film color profile in Photo and Portrait modes.")
        add("isSupportTextureColor", FeatureSafety.SAFE, "Unlocks Vivo Textured / Vivid / ZEISS Natural color-profile switcher in Photo mode.")
        add("isSupportVoiceShutter", FeatureSafety.SAFE, "Enables saying voice trigger words to snap photos hands-free.")
        add("isSupportLevelLine", FeatureSafety.SAFE, "Shows the horizontal tilt/level indicator in the viewfinder.")
        add("isSupportGridLine", FeatureSafety.SAFE, "Enables rule-of-thirds composition grid lines in Camera settings.")
        add("isSupportQrScan", FeatureSafety.SAFE, "Enables automatic QR code scanning directly in the standard Photo viewfinder.")
        add("isSupportGoogleLens", FeatureSafety.SAFE, "Shows the Google Lens quick-search shortcut inside the Camera app.")
        add("isSupportAutoMacro", FeatureSafety.SAFE, "Automatically switches to Macro mode when moving close to a subject.")
        add("isSupportMacroVideo", FeatureSafety.SAFE, "Allows shooting close-up Super Macro videos.")
        add("isSupportAllLens4K60", FeatureSafety.HARDWARE, "Allows 4K 60fps recording across auxiliary lenses (ultrawide/tele) in addition to the main 1x lens.")
        add("isSupportFront4K", FeatureSafety.HARDWARE, "Unlocks 4K video recording on the front selfie camera (requires sensor 4K readout support).")
        add("isSupportFront4K60", FeatureSafety.HARDWARE, "Unlocks 4K 60fps video recording on the front selfie camera (requires hardware readout support).")
        add("isSupportAudioZoom", FeatureSafety.SAFE, "Focuses directional microphone pickup toward the subject when zooming in during video.")
        add("isSupportWindNoiseReduction", FeatureSafety.SAFE, "Enables multi-microphone wind noise filtering during outdoor video recording.")
        add("isSupportVoiceEnhance", FeatureSafety.SAFE, "Boosts human voice clarity while suppressing background noise in video recording.")
    }

    private val splitRegex = Regex(
        "(?<=[a-z])(?=[A-Z0-9])|(?<=[A-Z])(?=[A-Z][a-z])|(?<=[0-9])(?=[A-Z][a-z])|(?<=[0-9][Kk])(?=[0-9])|[_-]+"
    )

    private val prefixRegex = Regex(
        "^(isSupport|isUnSupport|isNeed|isHas|isEnable|isDisable|is|has|get|support|enable|disable)_?",
        RegexOption.IGNORE_CASE
    )

    private val internalKeywords = listOf(
        "yuv", "nv21", "p010", "streamer", "vsync", "hal", "server", "sensor",
        "3a", "wnr", "mcnr", "mfnr", "earlyinit", "early_init", "buffer",
        "encoder", "decoder", "muxer", "pipeline", "algo", "ability",
        "permission", "configversion", "withmodule", "jpegpack", "twopass",
        "roi", "capacity", "fusion", "displayc", "defqcom", "ln2", "debug",
        "dump", "trace", "cache", "pool", "binder", "aidl", "hidl", "daemon",
        "session", "surface", "egl", "vulkan", "opencl", "dsp", "isp", "npu",
        "serverconfig", "nice", "maae", "super_ns", "aiae", "detectawb"
    )

    private val hardwareKeywords = listOf(
        "ois", "eis", "remosaic", "pixelshift", "pixel_shift", "raw", "dng",
        "hdr10", "dolby", "10bit", "log", "4k", "8k", "120fps", "240fps",
        "60fps", "bitrate", "memc", "tele", "periscope", "macro", "micro",
        "ultrawide", "aux", "laser", "tof", "lidar", "flicker", "gimbal",
        "aperture", "qcom", "snapdragon", "mtk", "dimensity", "sat",
        "autofocus", "frontaf", "pdaf", "dualpixel", "horizon", "vcs", "bionic"
    )

    private val tokenExpansions = mapOf(
        "eis" to "EIS stabilization",
        "els" to "EIS stabilization",
        "ois" to "OIS optical stabilization",
        "af" to "autofocus",
        "ae" to "auto exposure",
        "awb" to "auto white balance",
        "aeaf" to "AE/AF lock",
        "hdr" to "HDR",
        "raw" to "RAW",
        "dng" to "DNG RAW",
        "fov" to "field of view",
        "pip" to "Picture-in-Picture",
        "sat" to "SAT smooth lens zoom",
        "lut" to "LUT color grading",
        "nr" to "noise reduction",
        "wnr" to "wavelet noise reduction",
        "mcnr" to "motion-compensated noise reduction",
        "mfnr" to "multi-frame noise reduction",
        "yuv" to "YUV frame stream",
        "hal" to "Camera HAL",
        "isp" to "ISP",
        "mtk" to "MediaTek",
        "qcom" to "Qualcomm Snapdragon",
        "zeiss" to "ZEISS",
        "bokeh" to "portrait bokeh",
        "remosaic" to "high-res remosaic",
        "mic" to "microphone",
        "ui" to "UI",
        "ai" to "AI",
        "ar" to "AR",
        "3d" to "3D",
        "4k" to "4K",
        "8k" to "8K",
        "fps" to "FPS",
        "iso" to "ISO",
        "zsl" to "zero-shutter-lag",
        "doc" to "document",
        "exif" to "EXIF",
        "jpeg" to "JPEG",
        "heif" to "HEIF",
        "nv21" to "NV21 buffer",
        "p010" to "10-bit P010 format",
        "roi" to "Region-of-Interest",
        "vsync" to "VSync",
        "memc" to "MEMC frame interpolation",
        "c2pa" to "C2PA credentials",
        "hd" to "high-resolution",
        "3rd" to "third-party app",
        "vm" to "virtual",
        "vif" to "Vivo Image Fusion",
        "ns" to "Night Scene",
        "ln2" to "Low-Light V2",
        "hid" to "HID"
    )

    fun describe(featureName: String): FeatureInfo {
        curatedByLower[featureName.lowercase(Locale.ROOT)]?.let { return it }
        return autoDescribe(featureName)
    }

    private fun autoDescribe(featureName: String): FeatureInfo {
        val lower = featureName.lowercase(Locale.ROOT)
        val stripped = featureName.replace(prefixRegex, "").ifBlank { featureName }
        val rawTokens = splitRegex.split(stripped).filter { it.isNotBlank() }

        val phrase = rawTokens.joinToString(" ") { token ->
            val key = token.lowercase(Locale.ROOT)
            tokenExpansions[key] ?: key
        }.ifBlank { featureName }

        val isMtkOnly = lower.contains("mtk") && !lower.contains("qcom")
        val safety = when {
            internalKeywords.any { lower.contains(it) } -> FeatureSafety.INTERNAL
            hardwareKeywords.any { lower.contains(it) } -> FeatureSafety.HARDWARE
            else -> FeatureSafety.SAFE
        }

        val summary = when {
            isMtkOnly ->
                "MediaTek-specific camera option ($phrase). Leave off on Qualcomm Snapdragon devices."

            safety == FeatureSafety.INTERNAL ->
                "Internal camera HAL/pipeline switch ($phrase). Leave at default to avoid black screens or crashes."

            safety == FeatureSafety.HARDWARE ->
                "Hardware/ISP-dependent camera feature ($phrase). Requires matching sensor or chipset support."

            else ->
                "Controls $phrase behavior or availability in the Camera app."
        }

        return FeatureInfo(summary = summary, safety = safety, curated = false)
    }
}
