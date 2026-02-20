import 'package:flutter/material.dart';

import 'native_notification_service.dart';

void main() {
  WidgetsFlutterBinding.ensureInitialized();
  runApp(const NotificationDemoApp());
}

class NotificationDemoApp extends StatelessWidget {
  const NotificationDemoApp({super.key});

  @override
  Widget build(BuildContext context) {
    const seed = Color(0xFF0E639C);

    return MaterialApp(
      debugShowCheckedModeBanner: false,
      title: 'Sant notifikasyon',
      theme: ThemeData(
        useMaterial3: true,
        colorScheme: ColorScheme.fromSeed(seedColor: seed),
        scaffoldBackgroundColor: const Color(0xFFF3F7FC),
      ),
      home: const NotificationHomePage(),
    );
  }
}

class NotificationHomePage extends StatefulWidget {
  const NotificationHomePage({super.key});

  @override
  State<NotificationHomePage> createState() => _NotificationHomePageState();
}

class _NotificationHomePageState extends State<NotificationHomePage> {
  final NativeNotificationService _notificationService =
      NativeNotificationService();

  @override
  void initState() {
    super.initState();
    WidgetsBinding.instance.addPostFrameCallback((_) => _requestPermission());
  }

  Future<void> _requestPermission() async {
    final granted = await _notificationService.requestPermission();
    if (!mounted || granted) {
      return;
    }

    _showMessage(
      'Notifikasyon poko otorize. Peze nenpot bouton pou rekomanse demann lan.',
    );
  }

  Future<void> _runAction(
    Future<void> Function() action,
    String successMessage,
  ) async {
    try {
      await action();
      if (!mounted) {
        return;
      }
      _showMessage(successMessage);
    } catch (error) {
      if (!mounted) {
        return;
      }
      _showMessage('Ere: $error');
    }
  }

  void _showMessage(String message) {
    ScaffoldMessenger.of(context).hideCurrentSnackBar();
    ScaffoldMessenger.of(context).showSnackBar(
      SnackBar(content: Text(message)),
    );
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        centerTitle: true,
                title: const Text(
          'Sant notifikasyon',
          style: TextStyle(fontWeight: FontWeight.w700),
        ),
        flexibleSpace: Container(
          decoration: const BoxDecoration(
            gradient: LinearGradient(
              colors: [Color(0xFF0E639C), Color(0xFF2389D7)],
            ),
          ),
        ),
      ),
      body: SafeArea(
        child: SingleChildScrollView(
          padding: const EdgeInsets.all(20),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              const Text(
                'Notifikasyon disponib',
                style: TextStyle(fontSize: 24, fontWeight: FontWeight.w700),
              ),
              const SizedBox(height: 8),
              const Text(
                'Chak bouton anba a voye yon notifikasyon diferan sou Android.',
                style: TextStyle(color: Color(0xFF465568)),
              ),
              const SizedBox(height: 20),
              _NotificationActionCard(
                title: 'Notifikasyon rapid',
                description:
                    'Voye yon notifikasyon touswit sou aparey la.',
                icon: Icons.flash_on_rounded,
                onPressed: () => _runAction(
                  _notificationService.showImmediateNotification,
                  'Notifikasyon rapid la voye.',
                ),
              ),
              _NotificationActionCard(
                title: 'Notifikasyon pwograme',
                description:
                    'Pwograme yon notifikasyon ki paret 10 segonn apre ou klike.',
                icon: Icons.timer_outlined,
                onPressed: () => _runAction(
                  _notificationService.scheduleNotification,
                  'Notifikasyon an pwograme pou 10 segonn.',
                ),
              ),
              _NotificationActionCard(
                title: 'Notifikasyon repete',
                description:
                    'Lanse yon notifikasyon chak 15 minit jiskaske ou anile li.',
                icon: Icons.repeat_on_rounded,
                onPressed: () => _runAction(
                  _notificationService.scheduleRepeatingNotification,
                  'Notifikasyon repete yo aktive (chak 15 minit).',
                ),
              ),
              _NotificationActionCard(
                title: 'Notifikasyon ak teks long',
                description:
                    'Montre yon notifikasyon ak plis detay.',
                icon: Icons.article_outlined,
                onPressed: () => _runAction(
                  _notificationService.showBigTextNotification,
                  'Notifikasyon ak teks long la voye.',
                ),
              ),
              _NotificationActionCard(
                title: 'Sispann repete',
                description:
                    'Anile notifikasyon ki t ap repete yo.',
                icon: Icons.notifications_off_outlined,
                onPressed: () => _runAction(
                  _notificationService.cancelRepeatingNotification,
                  'Notifikasyon repete yo anile.',
                ),
              ),
              const SizedBox(height: 8),
              const _ResearchNote(),
            ],
          ),
        ),
      ),
    );
  }
}

class _NotificationActionCard extends StatelessWidget {
  const _NotificationActionCard({
    required this.title,
    required this.description,
    required this.icon,
    required this.onPressed,
  });

  final String title;
  final String description;
  final IconData icon;
  final VoidCallback onPressed;

  @override
  Widget build(BuildContext context) {
    return Container(
      margin: const EdgeInsets.only(bottom: 14),
      padding: const EdgeInsets.all(14),
      decoration: BoxDecoration(
        color: Colors.white,
        borderRadius: BorderRadius.circular(18),
        border: Border.all(color: const Color(0xFFD5DFEA)),
      ),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          SizedBox(
            width: double.infinity,
            child: FilledButton.icon(
              onPressed: onPressed,
              icon: Icon(icon),
              label: Padding(
                padding: const EdgeInsets.symmetric(vertical: 10),
                child: Text(title),
              ),
            ),
          ),
          const SizedBox(height: 10),
          Text(
            description,
            style: const TextStyle(color: Color(0xFF5A6677), height: 1.4),
          ),
        ],
      ),
    );
  }
}

class _ResearchNote extends StatelessWidget {
  const _ResearchNote();

  @override
  Widget build(BuildContext context) {
    return Container(
      padding: const EdgeInsets.all(14),
      decoration: BoxDecoration(
        color: const Color(0xFFE8F2FF),
        borderRadius: BorderRadius.circular(16),
      ),
      child: const Text(
        'Resous: flutter_local_notifications ak firebase_messaging '
        'se de solisyon estanda nan ekosistem Flutter.',
        style: TextStyle(height: 1.4),
      ),
    );
  }
}
