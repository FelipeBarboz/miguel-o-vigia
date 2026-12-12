package br.com.ovigia;

public final class EncounterProgressTest {
    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
    public static void main(String[] args) {
        var p = new EncounterProgress();
        for (int i = 0; i < 60; i++) p.tick(true, 4, true);
        check(p.tension() == 0 && p.cooldown() == 0, "Initial grace period");
        for (int i = 0; i < 25; i++) p.tick(true, 0, false);
        check(p.wantsApparition() && !p.wantsHunt(), "First apparition before hunt");
        p.appeared();
        for (int i = 0; i < 200; i++) p.tick(true, 0, false);
        check(!p.wantsHunt(), "Cannot skip the three warnings");
        p.appeared(); p.appeared();
        check(p.wantsHunt() && !p.wantsApparition(), "Hunt after three apparitions");
        int previous = p.tension();
        p.tick(false, 10, true);
        check(p.tension() == previous - 4, "Safe light reduces tension");
        p.rest();
        check(p.tension() == 0 && p.apparitions() == 0 && p.cooldown() == 180, "Reset after hunt");
        for (int i = 0; i < 180; i++) p.tick(true, 4, true);
        check(p.tension() == 0, "No tension during cooldown");
        p.tick(true, 4, true);
        check(p.tension() == 3, "Movement and sprinting accelerate tension");
        for (int i = 0; i < 10; i++) p.tick(false, 0, false);
        check(p.tension() == 0, "Tension never negative");
        p.rest();
        p.provokedByTotem();
        check(p.cooldown() == 0 && p.tension() == 60 && p.apparitions() == 1,
            "Totem provokes tension and warning even during rest");
        check(!p.wantsHunt(), "One totem warning cannot skip remaining warnings");
        p.provokedByTotem(); p.provokedByTotem(); p.provokedByTotem();
        check(p.apparitions() == 3 && p.wantsHunt(), "Totem warning count is capped at three");
        p.rest(); p.musicStopped();
        check(p.tension() == 200 && p.apparitions() == 3 && !p.wantsHunt(), "Music stops with tension spike and brief grace period");
        for (int i = 0; i < 10; i++) p.tick(true, 0, false);
        check(p.wantsHunt(), "Hunt eligible after musical grace period");
        var escalation = new EncounterProgress();
        for (int i = 0; i < 5; i++) escalation.manifested();
        check(escalation.power() == 5 && !escalation.atLimit(), "Five manifestations do not abduct");
        escalation.manifested();
        check(escalation.atLimit(), "Sixth manifestation reaches the realm threshold");
        for (int i = 0; i < 20; i++) escalation.manifested();
        check(escalation.power() == 6 && EncounterProgress.speedAt(100) == 0.74
            && EncounterProgress.damageAt(100) == 22, "Power, speed and damage are capped");
        escalation.rest();
        check(escalation.power() == 6, "Hunt rest does not erase escalation");
        check(EncounterProgress.speedAt(1) > 0.50 && EncounterProgress.damageAt(1) == 12,
            "First appearance is faster and stronger");
        var stain = new StainState();
        stain.hit();
        check(stain.remaining() == 160 && stain.alpha(0) <= 0.42F, "Stains have bounded duration and transparency");
        for (int i = 0; i < 1000; i++) stain.hit();
        check(stain.remaining() == 160 && stain.alpha(0) <= 0.42F, "Repeated attacks cannot stack opacity or duration");
        for (int i = 0; i < 130; i++) stain.tick();
        check(stain.alpha(0) > 0 && stain.alpha(0) < 0.42F, "Stains fade out");
        for (int i = 0; i < 30; i++) stain.tick();
        check(stain.alpha(0) == 0, "Stains disappear after eight seconds");
        stain.hit(); stain.clear();
        check(stain.remaining() == 0, "Death or world changes can clear the effect");
        var intro = new RealmIntroState();
        intro.enter();
        check(intro.active() && intro.remaining() == 200, "Realm intro starts with ten seconds");
        for (int i = 0; i < 199; i++) intro.tick();
        check(intro.active(), "Intro remains active until final tick");
        intro.tick();
        check(!intro.active() && intro.remaining() == 0, "Intro stops exactly at two hundred ticks");
        intro.enter(); intro.leave();
        check(!intro.active(), "Leaving realm cancels intro");
        intro.enter();
        check(intro.remaining() == 200, "Reentry starts a new intro");
        var sanity = new SanityState();
        check(sanity.value() == 100 && sanity.intensity() == 0, "Sanity begins healthy");
        sanity.lose(8);
        check(sanity.value() == 92 && sanity.intensity() > 0, "An appearance reduces sanity");
        sanity.lose(1000);
        check(sanity.value() == 0 && sanity.intensity() == 1, "Sanity effects are capped");
        sanity.recover(2);
        check(sanity.value() == 2, "Explicit recovery works");
        sanity.recover(1000);
        check(sanity.value() == 100, "Recovery cannot exceed full sanity");
        sanity.lose(-10); sanity.recover(-10);
        check(sanity.value() == 100, "Invalid negative changes are ignored");
        var permanent = new SanityState();
        permanent.lose(100);
        permanent.recover(25);
        check(permanent.value() == 25, "One food portion restores twenty-five points");
        for (int i = 0; i < 3; i++) permanent.recover(25);
        check(permanent.value() == 100, "Four food portions fully restore zero sanity");
        var chat = new ChatSequence();
        check(chat.next().equals("Oh mother god") && chat.next().equals("Fuck me!!"), "Chat alternates in the requested order");
        chat.next(); chat.next(); chat.next();
        check(chat.next().equals("Oh mother god"), "Chat cycles after five messages");
        var startled = new EncounterProgress(); startled.frighten();
        check(startled.tension() == 45 && startled.cooldown() == 10 && !startled.wantsHunt(), "Scare adds tension without skipping warnings");
        check(EncounterProgress.aggressiveSpeedAt(2, true) > EncounterProgress.speedAt(2)
            && EncounterProgress.aggressiveDamageAt(2, true) > EncounterProgress.damageAt(2), "Zero sanity increases aggression");
        check(EncounterProgress.aggressiveSpeedAt(6, true) == 0.74
            && EncounterProgress.aggressiveDamageAt(6, true) == 22, "Aggression respects the existing caps");
        var voice = new LowHealthVoice();
        check(!voice.trigger(10,36), "Voice stays silent above one-quarter health");
        check(voice.trigger(9,36), "Voice triggers at one-quarter health");
        check(!voice.trigger(8,36) && !voice.trigger(36,36) && !voice.trigger(1,36), "Voice never repeats after damage or healing");
        var lethalVoice = new LowHealthVoice();
        check(!lethalVoice.trigger(0,36) && !lethalVoice.trigger(-1,36), "Killing blows do not trigger a living plea");
        check(new LowHealthVoice().trigger(2,36), "Each new creature has an independent voice cue");
        var huntVoice = new HuntVoiceSequence();
        check(huntVoice.next() == 0, "First hunt uses first supplied audio");
        check(huntVoice.next() == 1 && huntVoice.next() == 2, "Following hunts alternate to second and third audio");
        check(huntVoice.next() == 0, "Fourth hunt returns to first audio");
        check(new HuntVoiceSequence().next() == 0 && huntVoice.next() == 1, "Players have independent cycles");
        var structures = new CursedStructureIndex();
        check(structures.nearest(0, 64, 0) == null, "Empty structure index returns null");
        check(structures.add(100, 80, 100, "casa_invertida"), "First structure position is accepted");
        check(!structures.add(100, 80, 100, "ruina_nether"), "Duplicate structure positions are ignored");
        check(structures.size() == 1, "Duplicate does not increase size");
        structures.add(20, 64, 20, "torre_impossivel");
        var closest = structures.nearest(0, 64, 0);
        check(closest != null && closest.variant().equals("torre_impossivel"), "Nearest structure returns closest entry");
        check(structures.nearest(0, 64, 0, 5).size() == 2, "Nearest list returns all available up to limit");
        check(closest.isInsideOrVeryNear(20, 64, 20) && closest.isInsideOrVeryNear(25, 70, 24),
            "Inside or very near structure triggers proximity");
        check(!closest.isInsideOrVeryNear(35, 64, 20) && !closest.isInsideOrVeryNear(20, 100, 20),
            "Far from structure does not trigger proximity");
        System.out.println("58 verificações de lógica concluídas.");
    }
}
