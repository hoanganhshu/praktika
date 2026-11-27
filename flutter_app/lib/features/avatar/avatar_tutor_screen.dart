import 'package:flutter/material.dart';
import 'package:crypto/crypto.dart';
import 'package:flutter_tts/flutter_tts.dart';
import 'package:http/http.dart' as http;
import 'package:just_audio/just_audio.dart';
import 'package:path_provider/path_provider.dart';
import 'package:speech_to_text/speech_to_text.dart' as stt;

import 'dart:async';
import 'dart:convert';
import 'dart:io';

import 'package:flutter/services.dart';

import '../../core/avatar/avatar_model_cache.dart';
import '../../core/device/device_checker.dart';
import '../../core/network/sumi_backend_api.dart';
import '../../core/theme/meliya_theme.dart';
import '../tutors/tutor_selection_view_model.dart';

class AvatarChatMessage {
  const AvatarChatMessage({
    required this.id,
    required this.isUser,
    required this.text,
    required this.translation,
    this.isTranslated = false,
    this.isPlayingAudio = false,
  });

  final String id;
  final bool isUser;
  final String text;
  final String translation;
  final bool isTranslated;
  final bool isPlayingAudio;

  AvatarChatMessage copyWith({bool? isTranslated, bool? isPlayingAudio}) =>
      AvatarChatMessage(
        id: id,
        isUser: isUser,
        text: text,
        translation: translation,
        isTranslated: isTranslated ?? this.isTranslated,
        isPlayingAudio: isPlayingAudio ?? this.isPlayingAudio,
      );
}

class AvatarTutorUiState {
  const AvatarTutorUiState({
    this.tutorId = 'leo',
    this.isMicActive = false,
    this.isMuted = false,
    this.isCameraOn = true,
    this.isFullscreen = false,
    this.showHint = false,
    this.messages = const [],
    this.isSending = false,
    this.conversationError,
  });

  final String tutorId;
  final bool isMicActive;
  final bool isMuted;
  final bool isCameraOn;
  final bool isFullscreen;
  final bool showHint;
  final List<AvatarChatMessage> messages;
  final bool isSending;
  final String? conversationError;

  AvatarTutorUiState copyWith({
    bool? isMicActive,
    bool? isMuted,
    bool? isCameraOn,
    bool? isFullscreen,
    bool? showHint,
    List<AvatarChatMessage>? messages,
    bool? isSending,
    String? conversationError,
    bool clearConversationError = false,
  }) => AvatarTutorUiState(
    tutorId: tutorId,
    isMicActive: isMicActive ?? this.isMicActive,
    isMuted: isMuted ?? this.isMuted,
    isCameraOn: isCameraOn ?? this.isCameraOn,
    isFullscreen: isFullscreen ?? this.isFullscreen,
    showHint: showHint ?? this.showHint,
    messages: messages ?? this.messages,
    isSending: isSending ?? this.isSending,
    conversationError: clearConversationError
        ? null
        : (conversationError ?? this.conversationError),
  );
}

class AvatarTutorViewModel extends ChangeNotifier {
  AvatarTutorViewModel({
    String tutorId = 'leo',
    this.roadmapNodeId,
    this.onTutorReply,
  }) : _state = AvatarTutorUiState(tutorId: tutorId);

  final String? roadmapNodeId;
  final ValueChanged<String>? onTutorReply;

  AvatarTutorUiState _state;
  AvatarTutorUiState get state => _state;

  void setMicActive(bool active) {
    _state = _state.copyWith(isMicActive: active);
    notifyListeners();
  }

  void toggleMute() {
    _state = _state.copyWith(isMuted: !_state.isMuted);
    notifyListeners();
  }

  void toggleCamera() {
    _state = _state.copyWith(isCameraOn: !_state.isCameraOn);
    notifyListeners();
  }

  void toggleFullscreen() {
    _state = _state.copyWith(isFullscreen: !_state.isFullscreen);
    notifyListeners();
  }

  void toggleHint() {
    _state = _state.copyWith(showHint: !_state.showHint);
    notifyListeners();
  }

  void toggleTranslate(String msgId) {
    final updated = _state.messages
        .map(
          (m) => m.id == msgId ? m.copyWith(isTranslated: !m.isTranslated) : m,
        )
        .toList();
    _state = _state.copyWith(messages: updated);
    notifyListeners();
  }

  /// Opens a real conversation turn instead of waiting for a fake sample card
  /// or for the learner to type first.
  Future<void> startConversation() async {
    if (_state.isSending || _state.messages.isNotEmpty) return;
    _state = _state.copyWith(isSending: true, clearConversationError: true);
    notifyListeners();
    try {
      if (roadmapNodeId != null) {
        final detail = await http
            .get(
              Uri.parse(
                '${SumiApiConfig.baseUrl}/api/v1/learning/roadmap/nodes/$roadmapNodeId',
              ),
            )
            .timeout(const Duration(seconds: 15));
        if (detail.statusCode != 200) {
          throw StateError('Không tải được câu mở đầu (${detail.statusCode}).');
        }
        final node = jsonDecode(detail.body) as Map<String, dynamic>;
        final scenes = node['scenes'] as List<dynamic>? ?? const [];
        if (scenes.isEmpty) {
          throw StateError('Node chưa có câu mở đầu cố định.');
        }
        final scene = Map<String, dynamic>.from(scenes.first as Map);
        final opening = (scene['tutor_opening'] as String? ?? '').trim();
        final openingTranslation =
            (scene['tutor_opening_translation'] as String? ?? '').trim();
        if (opening.isEmpty) throw StateError('Câu mở đầu đang trống.');
        _state = _state.copyWith(
          messages: [
            AvatarChatMessage(
              id: 'opening_$roadmapNodeId',
              isUser: false,
              text: opening,
              translation: openingTranslation,
            ),
          ],
          isSending: false,
        );
        onTutorReply?.call(opening);
        notifyListeners();
        return;
      }
      final response = await http
          .post(
            Uri.parse(_conversationUrl),
            headers: const {'Content-Type': 'application/json'},
            body: jsonEncode(
              roadmapNodeId == null
                  ? {
                      'text': 'Start this Chinese-learning session by greeting the learner and asking one short question.',
                      'systemPrompt': _systemPromptFor(_state.tutorId),
                    }
                  : {'text': '', 'sceneIndex': 0},
            ),
          )
          .timeout(const Duration(seconds: 25));
      if (response.statusCode != 200) {
        throw StateError(
          'Máy chủ chưa thể bắt đầu hội thoại (${response.statusCode}).',
        );
      }
      final text =
          (jsonDecode(response.body) as Map<String, dynamic>)['text']
              as String?;
      if (text == null || text.trim().isEmpty) {
        throw StateError('Máy chủ không trả về lời chào.');
      }
      final reply = _parseTutorReply(text.trim());
      _state = _state.copyWith(
        messages: [
          AvatarChatMessage(
            id: 't_${DateTime.now().millisecondsSinceEpoch}',
            isUser: false,
            text: reply.$1,
            translation: reply.$2,
          ),
        ],
        isSending: false,
      );
      onTutorReply?.call(reply.$1);
    } catch (error) {
      // A lesson still opens with its authored greeting when the backend is
      // unreachable. Subsequent online turns can resume when connectivity is
      // restored without exposing a SocketException in the UI.
      if (roadmapNodeId != null) {
        const opening = '你好，我是你的中文老师。我们一起练习吧。';
        _state = _state.copyWith(
          messages: [
            AvatarChatMessage(
              id: 'offline_opening_$roadmapNodeId',
              isUser: false,
              text: opening,
              translation: 'Xin chào! Tôi là giáo viên tiếng Trung của bạn. Chúng ta cùng luyện tập nhé.',
            ),
          ],
          isSending: false,
          clearConversationError: true,
        );
        onTutorReply?.call(opening);
      } else {
        const offlineText = '网络连接失败。请检查网络后再试一次。';
        _state = _state.copyWith(
          messages: const [
            AvatarChatMessage(
              id: 'offline_connection_opening',
              isUser: false,
              text: offlineText,
              translation:
                  'Kết nối mạng bị lỗi. Hãy kiểm tra mạng rồi thử lại nhé.',
            ),
          ],
          isSending: false,
          clearConversationError: true,
        );
        onTutorReply?.call(offlineText);
      }
    }
    notifyListeners();
  }

  Future<void> sendText(String text) async {
    final trimmed = text.trim();
    if (trimmed.isEmpty || _state.isSending) return;
    final userMsg = AvatarChatMessage(
      id: 'u_${DateTime.now().millisecondsSinceEpoch}',
      isUser: true,
      text: trimmed,
      translation: trimmed,
    );
    _state = _state.copyWith(
      messages: [..._state.messages, userMsg],
      showHint: false,
      isSending: true,
      clearConversationError: true,
    );
    notifyListeners();
    try {
      final response = await http
          .post(
            Uri.parse(_conversationUrl),
            headers: const {'Content-Type': 'application/json'},
            body: jsonEncode(
              roadmapNodeId == null
                  ? {
                      'text': trimmed,
                      'systemPrompt': _systemPromptFor(_state.tutorId),
                    }
                  : {'text': _sceneConversationContext(), 'sceneIndex': 0},
            ),
          )
          .timeout(const Duration(seconds: 25));
      if (response.statusCode != 200) {
        throw StateError(
          'Máy chủ chưa thể tạo câu trả lời (${response.statusCode}).',
        );
      }
      final text =
          (jsonDecode(response.body) as Map<String, dynamic>)['text']
              as String?;
      if (text == null || text.trim().isEmpty) {
        throw StateError('Máy chủ không trả về nội dung.');
      }
      final parsed = _parseTutorReply(text.trim());
      final reply = AvatarChatMessage(
        id: 't_${DateTime.now().millisecondsSinceEpoch}',
        isUser: false,
        text: parsed.$1,
        translation: parsed.$2,
      );
      _state = _state.copyWith(
        messages: [..._state.messages, reply],
        isSending: false,
      );
      onTutorReply?.call(parsed.$1);
    } catch (_) {
      const offlineText = '网络连接失败。请检查网络后再试一次。';
      final reply = AvatarChatMessage(
        id: 'offline_${DateTime.now().millisecondsSinceEpoch}',
        isUser: false,
        text: offlineText,
        translation: 'Kết nối mạng bị lỗi. Hãy kiểm tra mạng rồi thử lại nhé.',
      );
      _state = _state.copyWith(
        messages: [..._state.messages, reply],
        isSending: false,
        clearConversationError: true,
      );
      onTutorReply?.call(offlineText);
    }
    notifyListeners();
  }

  String _systemPromptFor(String tutorId) =>
      'You are $tutorId, a warm Mandarin tutor. Put concise Chinese on the first line and its Vietnamese translation on the second line. Correct gently and ask at most one question. Do not add labels or markdown.';

  String get _conversationUrl => roadmapNodeId == null
      ? '${SumiApiConfig.baseUrl}/api/v1/conversation/messages'
      : '${SumiApiConfig.baseUrl}/api/v1/learning/roadmap/nodes/$roadmapNodeId/conversation';

  (String, String) _parseTutorReply(String value) {
    final lines = value
        .split(RegExp(r'[\r\n]+'))
        .map((line) => line.trim())
        .where((line) => line.isNotEmpty)
        .toList();
    if (lines.length < 2) return (value, '');
    return (lines.first, lines.skip(1).join(' '));
  }

  String _sceneConversationContext() {
    final recent = _state.messages.length > 6
        ? _state.messages.sublist(_state.messages.length - 6)
        : _state.messages;
    final transcript = recent
        .map(
          (message) =>
              '${message.isUser ? 'Learner' : 'Tutor'}: ${message.text}',
        )
        .join('\n');
    final value =
        'Continue this conversation naturally. Do not restart or repeat the greeting.\n$transcript';
    return value.length <= 950 ? value : value.substring(value.length - 950);
  }
}

class AvatarTutorScreen extends StatefulWidget {
  const AvatarTutorScreen({
    this.tutorId = 'leo',
    this.roadmapNodeId,
    super.key,
  });
  final String tutorId;
  final String? roadmapNodeId;

  @override
  State<AvatarTutorScreen> createState() => _AvatarTutorScreenState();
}

class _AvatarTutorScreenState extends State<AvatarTutorScreen> {
  late final AvatarTutorViewModel _viewModel;
  final AvatarModelCache _modelCache = AvatarModelCache();
  final stt.SpeechToText _speech = stt.SpeechToText();
  final FlutterTts _tts = FlutterTts();
  final AudioPlayer _audioPlayer = AudioPlayer();
  static const MethodChannel _avatarChannel = MethodChannel(
    'sumi/avatar_runtime',
  );
  static const EventChannel _avatarFrames = EventChannel('sumi/avatar_frames');
  AvatarDownloadProgress? _downloadProgress;
  String? _downloadError;
  bool _isCheckingDevice = true;
  bool _isUnsupportedEmulator = false;
  bool _isPreparingRuntime = true;
  bool _isSubmittingSpeech = false;
  int _modelResolution = 128;
  String _liveSpeechText = '';
  Timer? _lipFrameTimer;
  int _speechSerial = 0;
  Map<String, dynamic>? _selectedRuntime;
  bool _serverOpeningAudioPending = true;
  StreamSubscription<dynamic>? _frameSubscription;
  int? _pendingAudioSerial;
  String? _pendingAudioPath;

  @override
  void initState() {
    super.initState();
    _viewModel = AvatarTutorViewModel(
      tutorId: widget.tutorId,
      roadmapNodeId: widget.roadmapNodeId,
      onTutorReply: _speakChinese,
    );
    _checkDeviceAndInit();
  }

  Future<void> _checkDeviceAndInit() async {
    final emulator = await DeviceChecker.isEmulator();
    if (!mounted) return;
    if (emulator) {
      setState(() {
        _isCheckingDevice = false;
        _isUnsupportedEmulator = true;
        _isPreparingRuntime = false;
      });
      return;
    }
    setState(() => _isCheckingDevice = false);
    _frameSubscription = _avatarFrames.receiveBroadcastStream().listen((event) {
      if (event is! Map) return;
      if (event['idle'] == true) return;
      if (event['requestId'] != _speechSerial) return;
      if (event['bufferReady'] == true) {
        unawaited(_startBufferedPlayback(_speechSerial));
      }
      if (event['audioCompleted'] == true) {
        unawaited(
          _avatarChannel.invokeMethod<void>('stopLipSync', {
            'requestId': _speechSerial,
          }),
        );
      }
    });
    _bootstrapConversation();
  }

  Future<void> _bootstrapConversation() async {
    await _ensureTutorRuntime();
    if (_selectedRuntime != null) {
      await _prepareIdleVideo();
      await _initializeVoiceAndConversation();
    }
  }

  Future<void> _ensureTutorRuntime() async {
    setState(() {
      _isPreparingRuntime = true;
      _downloadError = null;
    });
    try {
      // Chat starts from bundled 128px/224px models, so a DNS/backend outage
      // cannot block the avatar renderer. 128px is the default for both tutors.
      final selected = await _modelCache.selectBundledModel(
        widget.tutorId,
        _modelResolution,
      );
      _selectedRuntime = selected;
      if (mounted) {
        setState(() {
          _downloadProgress = AvatarDownloadProgress(
            completedBytes: 1,
            totalBytes: 1,
            label: 'Đang dùng model ${selected['resolution']}px cài sẵn',
          );
          _isPreparingRuntime = false;
        });
      }
    } catch (error) {
      if (mounted) {
        setState(() {
          _isPreparingRuntime = false;
          _downloadError = error.toString().replaceFirst('Exception: ', '');
        });
      }
    }
  }

  Future<void> _changeModelResolution(int resolution) async {
    if (_modelResolution == resolution || _isPreparingRuntime) return;
    setState(() {
      _modelResolution = resolution;
      _isPreparingRuntime = true;
      _downloadError = null;
    });
    await _ensureTutorRuntime();
  }

  @override
  void dispose() {
    unawaited(
      _avatarChannel.invokeMethod<void>('stopLipSync', {
        'requestId': _speechSerial,
        'dispose': true,
      }),
    );
    _speech.stop();
    _tts.stop();
    _lipFrameTimer?.cancel();
    _frameSubscription?.cancel();
    _audioPlayer.dispose();
    _viewModel.dispose();
    super.dispose();
  }

  Future<void> _configureVoice() async {
    final languageResult = await _tts.setLanguage('zh-CN');
    if (languageResult != 1) {
      throw StateError('Thiết bị chưa có giọng đọc tiếng Trung zh-CN.');
    }
    await _tts.setSpeechRate(0.42);
    await _tts.setPitch(1.0);
    await _tts.setVolume(1.0);
    await _tts.awaitSpeakCompletion(true);
    await _tts.awaitSynthCompletion(true);
  }

  Future<void> _initializeVoiceAndConversation() async {
    try {
      await _configureVoice();
      await _viewModel.startConversation();
    } catch (error) {
      if (!mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('Không khởi tạo được giọng nhân vật: $error')),
      );
    }
  }

  Future<void> _speakChinese(String text) async {
    if (text.trim().isEmpty || _viewModel.state.isMuted) return;
    // A native turn owns both the AudioTrack clock and a live GPU render
    // worker. Stopping only flutter_tts here left the previous worker alive
    // until its own audio callback, so a fast follow-up reply could contend
    // for the GPU and present stale frames. Tear down the old native epoch
    // before allocating the next one.
    final previousSerial = _speechSerial;
    if (previousSerial > 0) {
      await _avatarChannel.invokeMethod<void>('stopLipSync', {
        'requestId': previousSerial,
        // Preserve the last GPU frame while the next reply primes. Native
        // invalidates the old epoch but does not flash the overlay to idle.
        'preserveVisual': true,
      });
    }
    final serial = ++_speechSerial;
    // The idle clip is the always-on visual clock.  Do not pause it while
    // LiteRT is preparing its lead buffer: on a slower phone that used to
    // leave a frozen portrait on screen for several hundred milliseconds.
    // It is covered only when the first speech frame is ready to be played.
    await _tts.stop();
    final dir = await getApplicationSupportDirectory();
    final audioKey = sha256.convert(
      utf8.encode('${widget.tutorId}|${widget.roadmapNodeId}|${text.trim()}'),
    );
    // Keep a few authored, 24 kHz PCM-backed utterances inside the APK. This
    // lets the native player and lip-sync renderer be exercised when neither
    // the API nor DNS is available. The bundled route is raw PCM16LE, not a
    // WAV container, so native AudioTrack and the lip-sync model share one
    // PCM clock just like the reference runtime.
    // Until the streaming backend is online every native turn must use the
    // same known-good PCM16LE path.  Device TTS produces WAVs with variable
    // sample rate/lead time, which makes later turns drift from the primed
    // opening turn. The backend can later replace this asset with streamed
    // 24 kHz PCM without changing the player or render clock.
    final matchedOffline = _offlineTtsAssetFor(text.trim());
    final pcmFile = File(
      '${dir.path}/avatar_audio_$audioKey.pcm',
    );
    final wavFile = File(
      '${dir.path}/avatar_audio_$audioKey.wav',
    );
    if (!pcmFile.existsSync() && matchedOffline != null) {
      await _copyBundledAudio(matchedOffline, pcmFile);
    }
    if (_serverOpeningAudioPending) {
      _serverOpeningAudioPending = false;
      // Prefer the authored server audio, but synthesize locally when the
      // backend/DNS is unavailable so the fixed greeting is never silent.
      try {
        if (!pcmFile.existsSync()) {
          await _downloadFixedOpeningAudio(text.trim(), pcmFile);
        }
      } catch (_) {
        // The local TTS branch below creates the same utterance.
      }
    }
    if (!pcmFile.existsSync() &&
        (!wavFile.existsSync() || wavFile.lengthSync() <= 44)) {
      await _tts.setLanguage('zh-CN');
      await _tts.awaitSynthCompletion(true);
      final synthesis = await _tts.synthesizeToFile(
        text.trim(),
        wavFile.path,
        true,
      );
      if (serial != _speechSerial) return;
      if (synthesis != 1 ||
          !wavFile.existsSync() ||
          wavFile.lengthSync() <= 44) {
        debugPrint(
          'Sumi TTS synthesizeToFile failed (result=$synthesis, exists=${wavFile.existsSync()}, len=${wavFile.existsSync() ? wavFile.lengthSync() : 0}); falling back to speak()',
        );
        await _tts.speak(text.trim());
        return;
      }
    }
    final audioFile = pcmFile.existsSync() ? pcmFile : wavFile;
    try {
      final runtime = _selectedRuntime;
      if (runtime == null) throw StateError('Model nhân vật chưa sẵn sàng.');
      // Match the original native flow: build a short opening buffer, then let
      // audio become the master clock while inference continues in parallel.
      await _audioPlayer.stop();
      _pendingAudioSerial = serial;
      _pendingAudioPath = audioFile.path;
      final rendered = await _avatarChannel.invokeMapMethod<String, dynamic>(
        'renderLipSync',
        {
          'audioPath': audioFile.path,
          'avatarKey': widget.tutorId,
          'modelPath': runtime['modelPath'],
          'resolution': runtime['resolution'],
          'accelerator': runtime['accelerator'],
          'frameSkip': runtime['frameSkip'],
          'requestId': serial,
        },
      );
      if (serial != _speechSerial || rendered == null) return;
      // EventChannel delivery can race screen attachment. Never leave a valid
      // audio response silent merely because the buffer-ready event was lost.
      if (_pendingAudioSerial == serial) {
        await _startBufferedPlayback(serial);
      }
    } catch (error) {
      if (mounted) {
        ScaffoldMessenger.of(
          context,
        ).showSnackBar(SnackBar(content: Text('Lỗi render khẩu hình: $error')));
      }
      if (_pendingAudioSerial == serial) {
        _pendingAudioSerial = null;
        _pendingAudioPath = null;
        await _tts.speak(text.trim());
      } else {
        await _tts.speak(text.trim());
      }
    }
  }

  Future<void> _startBufferedPlayback(int serial) async {
    if (_pendingAudioSerial != serial || serial != _speechSerial) return;
    _pendingAudioSerial = null;
    final audioPath = _pendingAudioPath;
    _pendingAudioPath = null;
    if (audioPath == null) return;
    // Native ExoPlayer supplies the sole speech clock to the renderer.
    await _avatarChannel.invokeMethod<void>('startNativeLipSync', {
      'requestId': serial,
      'audioPath': audioPath,
    });
  }

  Future<void> _prepareIdleVideo() async {
    final asset = widget.tutorId == 'leo'
        ? 'assets/videos/leo_idle_24fps.mp4'
        : 'assets/videos/leo_idle_24fps.mp4';
    // Native AvatarSurface uses a TextureView/MediaCodec loop, like the
    // reference player. Flutter only copies the packaged asset once so native
    // receives an ordinary local file path.
    final bytes = await rootBundle.load(asset);
    final directory = await getApplicationSupportDirectory();
    final target = File('${directory.path}/${widget.tutorId}_idle_loop.mp4');
    if (!target.existsSync() || target.lengthSync() != bytes.lengthInBytes) {
      await target.writeAsBytes(bytes.buffer.asUint8List(
        bytes.offsetInBytes,
        bytes.lengthInBytes,
      ), flush: true);
    }
    await _avatarChannel.invokeMethod<void>('setNativeAvatarIdle', {
      'path': target.path,
    });
  }

  /// The node opening is synthesized once by the server with its protected
  /// Gemini key, cached there, then downloaded with the active chat runtime.
  Future<bool> _downloadFixedOpeningAudio(String text, File target) async {
    final request = await http
        .post(
          Uri.parse('${SumiApiConfig.baseUrl}/api/v1/tts/requests'),
          headers: const {'Content-Type': 'application/json'},
          body: jsonEncode({
            'text': text,
            'languageCode': 'zh-CN',
            'avatarKey': widget.tutorId,
            'speakingRate': 1.0,
            'emotion': 'opening',
          }),
        )
        .timeout(const Duration(seconds: 60));
    if (request.statusCode != 200) return false;
    final payload = jsonDecode(request.body) as Map<String, dynamic>;
    if (payload['status'] != 'READY' || payload['storage_url'] is! String) {
      return false;
    }
    final url = Uri.parse('${SumiApiConfig.baseUrl}${payload['storage_url']}');
    final audio = await http.get(url).timeout(const Duration(seconds: 60));
    if (audio.statusCode != 200 || audio.bodyBytes.length < 44) return false;
    await target.parent.create(recursive: true);
    await target.writeAsBytes(audio.bodyBytes, flush: true);
    return true;
  }

  String? _offlineTtsAssetFor(String text) {
    switch (text) {
      case '你好，我是你的中文老师。我们一起练习吧。':
        return 'assets/audio/offline_tts/greeting.pcm';
      case '网络连接失败。请检查网络后再试一次。':
        return 'assets/audio/offline_tts/network_error.pcm';
      case '很好！请跟我说：你好。':
        return 'assets/audio/offline_tts/practice_hello.pcm';
      case '你今天怎么样？':
        return 'assets/audio/offline_tts/how_are_you.pcm';
      default:
        return null;
    }
  }

  Future<void> _copyBundledAudio(String assetPath, File target) async {
    final bytes = await rootBundle.load(assetPath);
    await target.parent.create(recursive: true);
    await target.writeAsBytes(
      bytes.buffer.asUint8List(bytes.offsetInBytes, bytes.lengthInBytes),
      flush: true,
    );
  }

  Future<void> _toggleListening() async {
    if (_isSubmittingSpeech) return;
    if (_speech.isListening) {
      await _speech.stop();
      _viewModel.setMicActive(false);
      final text = _liveSpeechText.trim();
      if (text.isNotEmpty) {
        setState(() => _liveSpeechText = '');
        await _submitRecognizedSpeech(text);
      }
      return;
    }
    final ready = await _speech.initialize(
      onStatus: (status) {
        if (status == 'done' || status == 'notListening') {
          _viewModel.setMicActive(false);
        }
      },
      onError: (error) {
        _viewModel.setMicActive(false);
        if (mounted) {
          ScaffoldMessenger.of(context).showSnackBar(
            SnackBar(
              content: Text('Không nhận được giọng nói: ${error.errorMsg}'),
            ),
          );
        }
      },
    );
    if (!ready) {
      if (mounted) {
        ScaffoldMessenger.of(context).showSnackBar(
          const SnackBar(content: Text('Hãy cấp quyền microphone cho Sumi.')),
        );
      }
      return;
    }
    setState(() => _liveSpeechText = '');
    _viewModel.setMicActive(true);
    await _speech.listen(
      listenOptions: stt.SpeechListenOptions(
        localeId: 'zh_CN',
        listenFor: const Duration(seconds: 30),
        pauseFor: const Duration(seconds: 3),
        listenMode: stt.ListenMode.dictation,
      ),
      onResult: (result) async {
        if (mounted) setState(() => _liveSpeechText = result.recognizedWords);
        if (result.finalResult && result.recognizedWords.trim().isNotEmpty) {
          await _speech.stop();
          _viewModel.setMicActive(false);
          final text = result.recognizedWords.trim();
          if (mounted) setState(() => _liveSpeechText = '');
          await _submitRecognizedSpeech(text);
        }
      },
    );
  }

  Future<void> _submitRecognizedSpeech(String text) async {
    if (_isSubmittingSpeech || text.trim().isEmpty) return;
    _isSubmittingSpeech = true;
    try {
      await _viewModel.sendText(text.trim());
    } finally {
      _isSubmittingSpeech = false;
    }
  }

  void _openQuickInputSheet() {
    final ctrl = TextEditingController();
    showModalBottomSheet<void>(
      context: context,
      isScrollControlled: true,
      backgroundColor: Colors.white,
      shape: const RoundedRectangleBorder(
        borderRadius: BorderRadius.vertical(top: Radius.circular(24)),
      ),
      builder: (ctx) => Padding(
        padding: EdgeInsets.fromLTRB(
          20,
          18,
          20,
          MediaQuery.of(ctx).viewInsets.bottom + 20,
        ),
        child: Row(
          children: [
            Expanded(
              child: TextField(
                controller: ctrl,
                autofocus: true,
                style: const TextStyle(color: Color(0xFF111827)),
                decoration: const InputDecoration(
                  hintText: 'Nhập tin nhắn của bạn...',
                  hintStyle: TextStyle(color: Color(0xFF6B7280)),
                  border: OutlineInputBorder(
                    borderRadius: BorderRadius.all(Radius.circular(16)),
                  ),
                ),
                onSubmitted: (val) {
                  _viewModel.sendText(val);
                  Navigator.of(ctx).pop();
                },
              ),
            ),
            const SizedBox(width: 10),
            CircleAvatar(
              backgroundColor: const Color(0xFF702DFF),
              child: IconButton(
                icon: const Icon(Icons.send_rounded, color: Colors.white),
                onPressed: () {
                  _viewModel.sendText(ctrl.text);
                  Navigator.of(ctx).pop();
                },
              ),
            ),
          ],
        ),
      ),
    );
  }

  @override
  Widget build(BuildContext context) {
    final tutor = Tutors.byId(widget.tutorId);

    if (_isCheckingDevice) {
      return Scaffold(
        backgroundColor: Colors.white,
        body: SafeArea(
          child: Column(
            children: [
              Padding(
                padding: const EdgeInsets.fromLTRB(16, 8, 16, 10),
                child: Align(
                  alignment: Alignment.centerLeft,
                  child: _LightCircleBtn(
                    icon: Icons.close_rounded,
                    onTap: () => Navigator.of(context).pop(),
                  ),
                ),
              ),
              const Expanded(
                child: Center(child: CircularProgressIndicator()),
              ),
            ],
          ),
        ),
      );
    }

    if (_isUnsupportedEmulator) {
      return Scaffold(
        backgroundColor: const Color(0xFF0E0E12),
        body: SafeArea(
          child: Column(
            children: [
              Padding(
                padding: const EdgeInsets.fromLTRB(16, 8, 16, 10),
                child: Align(
                  alignment: Alignment.centerLeft,
                  child: GestureDetector(
                    onTap: () => Navigator.of(context).pop(),
                    child: Container(
                      width: 42,
                      height: 42,
                      decoration: const BoxDecoration(
                        color: Color(0xFF1C1C24),
                        shape: BoxShape.circle,
                      ),
                      child: const Icon(
                        Icons.arrow_back_rounded,
                        color: Colors.white,
                        size: 22,
                      ),
                    ),
                  ),
                ),
              ),
              Expanded(
                child: Center(
                  child: Padding(
                    padding: const EdgeInsets.symmetric(horizontal: 28),
                    child: Column(
                      mainAxisSize: MainAxisSize.min,
                      children: [
                        Container(
                          width: 82,
                          height: 82,
                          decoration: BoxDecoration(
                            shape: BoxShape.circle,
                            color: const Color(0xFF702DFF).withValues(alpha: 0.16),
                          ),
                          child: const Icon(
                            Icons.phonelink_erase_rounded,
                            size: 40,
                            color: Color(0xFFA78BFA),
                          ),
                        ),
                        const SizedBox(height: 22),
                        const Text(
                          'Không hoạt động trên thiết bị này',
                          textAlign: TextAlign.center,
                          style: TextStyle(
                            fontSize: 21,
                            fontWeight: FontWeight.w800,
                            color: Colors.white,
                          ),
                        ),
                        const SizedBox(height: 10),
                        const Text(
                          'Tính năng trò chuyện trực tiếp với gia sư AI 3D không hỗ trợ chạy trên máy ảo. Bạn vẫn có thể quay lại để sử dụng các tính năng khác.',
                          textAlign: TextAlign.center,
                          style: TextStyle(
                            fontSize: 14.5,
                            height: 1.45,
                            color: Color(0xFF9CA3AF),
                          ),
                        ),
                        const SizedBox(height: 28),
                        SizedBox(
                          width: 200,
                          height: 48,
                          child: ElevatedButton(
                            onPressed: () => Navigator.of(context).pop(),
                            style: ElevatedButton.styleFrom(
                              backgroundColor: MeliyaColors.purple,
                              foregroundColor: Colors.white,
                              shape: RoundedRectangleBorder(
                                borderRadius: BorderRadius.circular(16),
                              ),
                            ),
                            child: const Text(
                              'Quay lại',
                              style: TextStyle(
                                fontSize: 15.5,
                                fontWeight: FontWeight.w700,
                              ),
                            ),
                          ),
                        ),
                      ],
                    ),
                  ),
                ),
              ),
            ],
          ),
        ),
      );
    }

    return ListenableBuilder(
      listenable: _viewModel,
      builder: (context, _) {
        final state = _viewModel.state;
        return Scaffold(
          backgroundColor: Colors.white,
          body: SafeArea(
            child: Column(
              children: [
                // Top Bar matching screen_f006
                Padding(
                  padding: const EdgeInsets.fromLTRB(16, 8, 16, 10),
                  child: Row(
                    mainAxisAlignment: MainAxisAlignment.spaceBetween,
                    children: [
                      _LightCircleBtn(
                        icon: Icons.close_rounded,
                        onTap: () => Navigator.of(context).pop(),
                      ),
                      GestureDetector(
                        onTap: () => showDialog<void>(
                          context: context,
                          builder: (ctx) => AlertDialog(
                            backgroundColor: const Color(0xFF18181D),
                            title: Text('Gia sư ${tutor.name}'),
                            content: Text(
                              'Giọng đọc: ${tutor.accent}\nChế độ: Hội thoại 1-1 tiếng Trung (HSK 1).',
                            ),
                            actions: [
                              TextButton(
                                onPressed: () => Navigator.of(ctx).pop(),
                                child: const Text('Đóng'),
                              ),
                            ],
                          ),
                        ),
                        child: Row(
                          mainAxisSize: MainAxisSize.min,
                          children: [
                            Text(
                              tutor.name,
                              style: const TextStyle(
                                fontSize: 19,
                                fontWeight: FontWeight.w800,
                                color: Color(0xFF111827),
                              ),
                            ),
                            const SizedBox(width: 4),
                            const Icon(
                              Icons.keyboard_arrow_down_rounded,
                              color: Color(0xFF374151),
                              size: 20,
                            ),
                          ],
                        ),
                      ),
                      PopupMenuButton<int>(
                        tooltip: 'Chuyển model',
                        onSelected: _changeModelResolution,
                        itemBuilder: (_) => const [
                          PopupMenuItem(
                            value: 128,
                            child: Text('Model 128px · nhanh'),
                          ),
                          PopupMenuItem(
                            value: 224,
                            child: Text('Model 224px · nét hơn'),
                          ),
                        ],
                        child: Container(
                          constraints: const BoxConstraints(minWidth: 42),
                          height: 42,
                          alignment: Alignment.center,
                          padding: const EdgeInsets.symmetric(horizontal: 9),
                          decoration: BoxDecoration(
                            color: const Color(0xFFF1F1F5),
                            borderRadius: BorderRadius.circular(21),
                          ),
                          child: Text(
                            '${_modelResolution}px',
                            style: const TextStyle(
                              color: Color(0xFF374151),
                              fontSize: 11,
                              fontWeight: FontWeight.w800,
                            ),
                          ),
                        ),
                      ),
                    ],
                  ),
                ),
                // Avatar Video Card
                Padding(
                  padding: const EdgeInsets.symmetric(horizontal: 16),
                  child: AnimatedContainer(
                    duration: const Duration(milliseconds: 220),
                    height: state.isFullscreen ? 380 : 250,
                    width: double.infinity,
                    decoration: BoxDecoration(
                      borderRadius: BorderRadius.circular(28),
                      color: const Color(0xFF4C3D7A),
                      boxShadow: [
                        BoxShadow(
                          color: Colors.black.withValues(alpha: 0.12),
                          blurRadius: 18,
                          offset: const Offset(0, 8),
                        ),
                      ],
                    ),
                    clipBehavior: Clip.antiAlias,
                    child: Stack(
                      fit: StackFit.expand,
                      children: [
                        if (state.isCameraOn)
                          const AndroidView(
                            viewType: 'sumi/native_avatar',
                            layoutDirection: TextDirection.ltr,
                          )
                        else
                          const Center(
                            child: Icon(
                              Icons.videocam_off_rounded,
                              size: 48,
                              color: Colors.white54,
                            ),
                          ),
                        // Bottom overlay controls
                        Positioned(
                          left: 14,
                          right: 14,
                          bottom: 14,
                          child: Row(
                            mainAxisAlignment: MainAxisAlignment.spaceBetween,
                            children: [
                              _OverlayDarkBtn(
                                icon: state.isFullscreen
                                    ? Icons.fullscreen_exit_rounded
                                    : Icons.fullscreen_rounded,
                                onTap: _viewModel.toggleFullscreen,
                              ),
                              Row(
                                children: [
                                  _OverlayDarkBtn(
                                    icon: state.isMuted
                                        ? Icons.volume_off_rounded
                                        : Icons.volume_up_rounded,
                                    onTap: _viewModel.toggleMute,
                                  ),
                                  const SizedBox(width: 10),
                                  _OverlayDarkBtn(
                                    icon: state.isCameraOn
                                        ? Icons.videocam_rounded
                                        : Icons.videocam_off_rounded,
                                    onTap: _viewModel.toggleCamera,
                                  ),
                                ],
                              ),
                            ],
                          ),
                        ),
                        if (_isPreparingRuntime || _downloadError != null)
                          _RuntimeDownloadOverlay(
                            progress: _downloadProgress,
                            error: _downloadError,
                            onRetry: _ensureTutorRuntime,
                          ),
                      ],
                    ),
                  ),
                ),
                const SizedBox(height: 14),
                // Live Transcript Messages
                Expanded(
                  child: ListView.separated(
                    padding: const EdgeInsets.fromLTRB(16, 4, 16, 12),
                    itemCount:
                        state.messages.length +
                        (state.isSending || state.conversationError != null
                            ? 1
                            : 0),
                    separatorBuilder: (_, _) => const SizedBox(height: 12),
                    itemBuilder: (_, index) {
                      if (index >= state.messages.length) {
                        return Align(
                          alignment: Alignment.centerLeft,
                          child: Text(
                            state.isSending
                                ? '${tutor.name} đang trả lời…'
                                : state.conversationError!,
                            style: TextStyle(
                              color: state.conversationError == null
                                  ? const Color(0xFF6B7280)
                                  : Colors.redAccent,
                              fontSize: 13,
                            ),
                          ),
                        );
                      }
                      final msg = state.messages[index];
                      if (msg.isUser) {
                        return Align(
                          alignment: Alignment.centerRight,
                          child: Container(
                            constraints: const BoxConstraints(maxWidth: 295),
                            padding: const EdgeInsets.symmetric(
                              horizontal: 18,
                              vertical: 14,
                            ),
                            decoration: const BoxDecoration(
                              color: Color(0xFF702DFF),
                              borderRadius: BorderRadius.only(
                                topLeft: Radius.circular(24),
                                bottomLeft: Radius.circular(24),
                                topRight: Radius.circular(24),
                                bottomRight: Radius.circular(6),
                              ),
                            ),
                            child: Row(
                              mainAxisSize: MainAxisSize.min,
                              children: [
                                Flexible(
                                  child: Text(
                                    msg.text,
                                    style: const TextStyle(
                                      fontSize: 15,
                                      fontWeight: FontWeight.w500,
                                      color: Colors.white,
                                    ),
                                  ),
                                ),
                                const SizedBox(width: 8),
                                GestureDetector(
                                  onTap: () => showDialog<void>(
                                    context: context,
                                    builder: (ctx) => AlertDialog(
                                      backgroundColor: const Color(0xFF18181D),
                                      title: const Text('Nhận xét câu nói'),
                                      content: Text(
                                        'Câu của bạn: "${msg.text}"\n\nGợi ý: Phát âm rõ thanh điệu và giữ nhịp tự nhiên khi giao tiếp.',
                                      ),
                                      actions: [
                                        TextButton(
                                          onPressed: () => Navigator.of(ctx).pop(),
                                          child: const Text('Đã hiểu'),
                                        ),
                                      ],
                                    ),
                                  ),
                                  child: Container(
                                    width: 22,
                                    height: 22,
                                    decoration: BoxDecoration(
                                      shape: BoxShape.circle,
                                      color: Colors.white.withValues(alpha: 0.22),
                                    ),
                                    child: const Icon(
                                      Icons.question_mark_rounded,
                                      size: 13,
                                      color: Colors.white,
                                    ),
                                  ),
                                ),
                              ],
                            ),
                          ),
                        );
                      }
                      return Align(
                        alignment: Alignment.centerLeft,
                        child: Container(
                          constraints: const BoxConstraints(maxWidth: 315),
                          padding: const EdgeInsets.fromLTRB(16, 14, 16, 12),
                          decoration: BoxDecoration(
                            color: const Color(0xFFF3F4F6),
                            borderRadius: BorderRadius.circular(20),
                          ),
                          child: Column(
                            crossAxisAlignment: CrossAxisAlignment.start,
                            children: [
                              Text(
                                msg.text,
                                style: const TextStyle(
                                  fontSize: 15,
                                  height: 1.38,
                                  color: Color(0xFF111827),
                                ),
                              ),
                              if (msg.isTranslated &&
                                  msg.translation.isNotEmpty) ...[
                                const SizedBox(height: 8),
                                Text(
                                  msg.translation,
                                  style: const TextStyle(
                                    fontSize: 13.5,
                                    height: 1.35,
                                    color: Color(0xFF6D28D9),
                                  ),
                                ),
                              ],
                              const SizedBox(height: 10),
                              Row(
                                children: [
                                  GestureDetector(
                                    onTap: () => _speakChinese(msg.text),
                                    child: const Icon(
                                      Icons.volume_up_rounded,
                                      size: 18,
                                      color: Color(0xFF6B7280),
                                    ),
                                  ),
                                  const SizedBox(width: 14),
                                  GestureDetector(
                                    onTap: () =>
                                        _viewModel.toggleTranslate(msg.id),
                                    child: Icon(
                                      Icons.translate_rounded,
                                      size: 18,
                                      color: msg.isTranslated
                                          ? const Color(0xFF702DFF)
                                          : const Color(0xFF6B7280),
                                    ),
                                  ),
                                ],
                              ),
                            ],
                          ),
                        ),
                      );
                    },
                  ),
                ),
                // Hint Suggestion Pill ("💡 Nói gì đây?")
                Padding(
                  padding: const EdgeInsets.symmetric(horizontal: 16),
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.end,
                    children: [
                      if (state.showHint)
                        GestureDetector(
                          onTap: () => _viewModel.sendText(
                            '我的国家是越南，以河粉闻名。',
                          ),
                          child: Container(
                            margin: const EdgeInsets.only(bottom: 8),
                            padding: const EdgeInsets.symmetric(
                              horizontal: 14,
                              vertical: 10,
                            ),
                            decoration: BoxDecoration(
                              color: const Color(0xFFF3E8FF),
                              borderRadius: BorderRadius.circular(16),
                            ),
                            child: const Text(
                              'Gợi ý: "我的国家是越南，以河粉闻名。" (Wǒ de guójiā shì Yuènán...)',
                              style: TextStyle(
                                fontSize: 13,
                                fontWeight: FontWeight.w600,
                                color: Color(0xFF5B21B6),
                              ),
                            ),
                          ),
                        ),
                      Align(
                        alignment: Alignment.centerRight,
                        child: GestureDetector(
                          onTap: _viewModel.toggleHint,
                          child: Container(
                            padding: const EdgeInsets.symmetric(
                              horizontal: 14,
                              vertical: 9,
                            ),
                            decoration: BoxDecoration(
                              color: const Color(0xFFF3E8FF),
                              borderRadius: BorderRadius.circular(20),
                            ),
                            child: const Row(
                              mainAxisSize: MainAxisSize.min,
                              children: [
                                Icon(
                                  Icons.lightbulb_outline_rounded,
                                  size: 16,
                                  color: Color(0xFF702DFF),
                                ),
                                SizedBox(width: 6),
                                Text(
                                  'Nói gì đây?',
                                  style: TextStyle(
                                    fontSize: 13.5,
                                    fontWeight: FontWeight.w700,
                                    color: Color(0xFF702DFF),
                                  ),
                                ),
                              ],
                            ),
                          ),
                        ),
                      ),
                    ],
                  ),
                ),
                // Bottom Controls: + text input | Center 68dp Purple Mic
                if (_liveSpeechText.isNotEmpty)
                  Padding(
                    padding: const EdgeInsets.fromLTRB(22, 0, 22, 8),
                    child: Text(
                      _liveSpeechText,
                      textAlign: TextAlign.center,
                      style: const TextStyle(
                        color: Color(0xFF702DFF),
                        fontSize: 15,
                        fontWeight: FontWeight.w600,
                      ),
                    ),
                  ),
                Padding(
                  padding: const EdgeInsets.fromLTRB(22, 8, 22, 14),
                  child: Row(
                    mainAxisAlignment: MainAxisAlignment.spaceBetween,
                    children: [
                      _LightCircleBtn(
                        icon: Icons.add_rounded,
                        size: 50,
                        iconSize: 26,
                        onTap: _openQuickInputSheet,
                      ),
                      GestureDetector(
                        onTap: _toggleListening,
                        child: Container(
                          width: 68,
                          height: 68,
                          decoration: BoxDecoration(
                            shape: BoxShape.circle,
                            color: state.isMicActive
                                ? MeliyaColors.red
                                : const Color(0xFF702DFF),
                            boxShadow: [
                              BoxShadow(
                                color:
                                    (state.isMicActive
                                            ? MeliyaColors.red
                                            : const Color(0xFF702DFF))
                                        .withValues(alpha: 0.42),
                                blurRadius: 24,
                                spreadRadius: 3,
                              ),
                            ],
                          ),
                          child: Icon(
                            state.isMicActive
                                ? Icons.stop_rounded
                                : Icons.mic_rounded,
                            color: Colors.white,
                            size: 30,
                          ),
                        ),
                      ),
                      const SizedBox(width: 50),
                    ],
                  ),
                ),
              ],
            ),
          ),
        );
      },
    );
  }
}

class _RuntimeDownloadOverlay extends StatelessWidget {
  const _RuntimeDownloadOverlay({
    required this.progress,
    required this.error,
    required this.onRetry,
  });

  final AvatarDownloadProgress? progress;
  final String? error;
  final VoidCallback onRetry;

  @override
  Widget build(BuildContext context) {
    final failed = error != null;
    final percent = ((progress?.fraction ?? 0) * 100).round();
    return Positioned.fill(
      child: ColoredBox(
        color: Colors.black.withValues(alpha: 0.72),
        child: Center(
          child: Padding(
            padding: const EdgeInsets.all(24),
            child: Column(
              mainAxisSize: MainAxisSize.min,
              children: [
                if (!failed)
                  const CircularProgressIndicator(color: Colors.white)
                else
                  const Icon(
                    Icons.cloud_off_rounded,
                    color: Colors.white,
                    size: 34,
                  ),
                const SizedBox(height: 14),
                Text(
                  failed
                      ? 'Không tải được model'
                      : 'Đang tải dữ liệu gia sư… $percent%',
                  textAlign: TextAlign.center,
                  style: const TextStyle(
                    color: Colors.white,
                    fontSize: 16,
                    fontWeight: FontWeight.w800,
                  ),
                ),
                const SizedBox(height: 6),
                Text(
                  failed
                      ? error!
                      : (progress?.label ?? 'Đang kiểm tra model đã tải'),
                  textAlign: TextAlign.center,
                  style: const TextStyle(
                    color: Color(0xFFD1D5DB),
                    fontSize: 13,
                  ),
                ),
                if (failed) ...[
                  const SizedBox(height: 14),
                  FilledButton.icon(
                    onPressed: onRetry,
                    icon: const Icon(Icons.refresh_rounded),
                    label: const Text('Tải lại'),
                  ),
                ],
              ],
            ),
          ),
        ),
      ),
    );
  }
}

class _LightCircleBtn extends StatelessWidget {
  const _LightCircleBtn({
    required this.icon,
    required this.onTap,
    this.size = 42,
    this.iconSize = 20,
  });

  final IconData icon;
  final VoidCallback onTap;
  final double size;
  final double iconSize;

  @override
  Widget build(BuildContext context) {
    return Material(
      color: const Color(0xFFF3F4F6),
      shape: const CircleBorder(),
      child: InkWell(
        customBorder: const CircleBorder(),
        onTap: onTap,
        child: SizedBox(
          width: size,
          height: size,
          child: Icon(icon, size: iconSize, color: const Color(0xFF1F2937)),
        ),
      ),
    );
  }
}

class _OverlayDarkBtn extends StatelessWidget {
  const _OverlayDarkBtn({required this.icon, required this.onTap});
  final IconData icon;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    return Material(
      color: Colors.black.withValues(alpha: 0.48),
      shape: const CircleBorder(),
      child: InkWell(
        customBorder: const CircleBorder(),
        onTap: onTap,
        child: SizedBox(
          width: 38,
          height: 38,
          child: Icon(icon, size: 19, color: Colors.white),
        ),
      ),
    );
  }
}
