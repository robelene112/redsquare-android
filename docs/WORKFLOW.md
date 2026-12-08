# Development workflow

## Integrating Spaces and the next ordinary beta in #147

Signed 0.1.155 is staged at product source `b8c332de1`. The complete HTTP
response matched the rebuilt 111,806,885-byte APK and the established signing
certificate. Its SHA256 is `a9f3c53f217f4f46c56dcd84cc9122e3ccb9832be7e8531eb9901b0867e690fb`.
Signed upgrades from 139 pass on
[Android 10](https://github.com/robelene112/redsquare-android/actions/runs/45766540642)
and [Android 17](https://github.com/robelene112/redsquare-android/actions/runs/45766540656).
The upgrades from 142 also pass on
[Android 10](https://github.com/robelene112/redsquare-android/actions/runs/45766540668)
and [Android 17](https://github.com/robelene112/redsquare-android/actions/runs/45766540470).
Each run verifies the complete HTTPS APK, a clean cold install, a signed update,
and recovery of identity, writing and saved module work in a fresh process.
The ordinary beta channel serves 0.1.142 during release verification.

The held Search and Activity reads re-open the same exact target after native
recreation on [Android 10](https://github.com/robelene112/redsquare-android/actions/runs/45763478050)
and [Android 17](https://github.com/robelene112/redsquare-android/actions/runs/45763478145).
Both originals include the actual notification, two separately verified Search
reads, 13 exact reply reads, Back cancellation before the exit animation can
advance, the late callback rejection and a different cold process. The signed
service test verifies that opening an older captured row preserves newer unread
activity and that a retraction can move the group to an older position. Both
[Android 10](https://github.com/robelene112/redsquare-android/actions/runs/45764628360)
and [Android 17](https://github.com/robelene112/redsquare-android/actions/runs/45764628043)
show the Space name above its channel and the complete Join room control in
landscape, including 200% text on Android 17. The crossed test also retains the
independent live room session, attachment and actual keyboard.

The original [Android 17 Chat partition](https://github.com/robelene112/redsquare-android/actions/runs/45764683534)
shows the restored first-use draft with the editor focused, then reaches the
ten-second IME deadline after a semantic click. The
[targeted real touchscreen test](https://github.com/robelene112/redsquare-android/actions/runs/45769385315)
completes both widths, including the restored large-text draft and actual IME,
with the same deadline.

The complete
[Android 10 catalogue](https://github.com/robelene112/redsquare-android/actions/runs/45764683719)
passes all three partitions on the 0.1.155 product source. Independent
comparison of all three original archives finds the exact 922 contracted test
identities, 347 test classes and 280 retained evidence archives. The next
[Android 17 Social partition](https://github.com/robelene112/redsquare-android/actions/runs/45770548373)
times out waiting for Home after selecting Save draft. Its captured screen
still shows the edited draft, the enabled Save draft control and the open
IME. The following focused retests on
[Android 10](https://github.com/robelene112/redsquare-android/actions/runs/45776222650)
and [Android 17](https://github.com/robelene112/redsquare-android/actions/runs/45776222555)
both pass. Each taps the enabled control through native touch input and
records saved, edited and restored text at 320dp in both themes. The
ten-second home deadline stays in place. The unsuccessful parent still
supplies no whole-app Android 17 acceptance for this candidate.

The fresh [full Android 17 run](https://github.com/robelene112/redsquare-android/actions/runs/46049875014)
passes all three partitions at `d4b134c6e`. The independent archive
comparison matches all 923 test identities, 347 classes and 280 evidence
archives. The three originals include 395 normal completions, 55 deliberate
process interruptions and 54 continuity records.
The fresh [full Android 10 run](https://github.com/robelene112/redsquare-android/actions/runs/46055503716)
checks out the same `d4b134c6e` source. All three partitions pass. Independent
comparison matches 922 test identities, 347 classes and 280 evidence archives.
Both Android versions have a complete successful parent for this product
source.

Full scale measurements [18](https://github.com/robelene112/redsquare-android/actions/runs/45753375523),
[19](https://github.com/robelene112/redsquare-android/actions/runs/45757606956)
and [20](https://github.com/robelene112/redsquare-android/actions/runs/45760630273)
complete all 100 lifecycle switches with matched rendered reading geometry.
Their conservative warm miss bounds were 17.16%, 13.68% and 8.75%, above the
original 5% limit. Slowest cold samples were 672.78ms, 771.82ms and 613.66ms.
In run 19 the main thread waits 575.14ms for a frame whose render thread
spends 500.17ms flushing Skia commands, including shader compilation.
The [exact 0.1.155 run](https://github.com/robelene112/redsquare-android/actions/runs/45764628265)
completes all 100 switches and measures a 12.10% warm miss bound, a 657.59ms
maximum cold sample and 60.21ms reaction feedback at p95. During warm scroll
the render thread spends 11.09ms on average in DrawFrames and 8.92ms in EGL
swap. The main thread averages 0.54ms for Compose measurement and layout.
Across the same 20 swipe windows, the system's FrameTimeline attributes 50
app records to an app deadline miss, including combined causes, and records
two late SurfaceFlinger CPU deadline misses. This attribution is diagnostic.
The release calculation uses the frozen app frame deadlines and missing-frame
bound.

The [isolated avatar render comparison](https://github.com/robelene112/redsquare-android/actions/runs/45765669722)
stops on the second background return. Its retained warm snapshots measure a
21.33% miss bound and its slowest cold sample reaches 847.64ms. The alternate
renderer remains on the diagnostic branch. The native failure shows the old
channel and the navigation warning. A background inventory projection held the
local lock for 10.49 seconds. The first lifecycle observation could match the
old channel name while the navigation save was still pending. The next inbound
link reached that transition before the previous coroutine released it.

Source `eb848d099` waits for the active navigation guard before admitting the
latest signed route and defers full list projection when the overview and drawer
are hidden. The updated lifecycle observer requires the exact linked message
on each return to the hot channel. The exact-link checks pass on
[Android 10](https://github.com/robelene112/redsquare-android/actions/runs/45772264522)
and [Android 17](https://github.com/robelene112/redsquare-android/actions/runs/45772264418).

[The full-scale retest](https://github.com/robelene112/redsquare-android/actions/runs/45772264500)
stops in the crossed-scroll capture before the 100 lifecycle switches. An
offscreen row retains its prior measured position for one frame. The two
other shared rows move with the 157.71px native scroll. The expected new
position of the exiting row is 1651.71px, below the 1522px viewport edge.
The fixture observes only attached rows whose message keys are present in the
current drawn lazy-list layout. The frame joins and 2px limit remain in place.

The same run has all 20 warm swipe snapshots. The independent replay counts
230 missed deadlines among 713 observed frames, with five more frames absent
from the retained scroll samples. The conservative bound is 32.73% against
the required 5%. A retained cold sample reaches 1089.04ms against the 700ms
ceiling. This failed run supplies diagnostic timing only. The ordinary beta
remains at 0.1.142.

The short performance comparison uses the existing Android 17 scale smoke
scope with a `paired:<exact commit>` source override. It installs both builds
on one KVM emulator and imports the same authenticated fixture database into
each fresh installation. It observes three cold processes and three measured
scroll rounds after warm-up. The 12 Spaces and 384 records in the hot channel
make this a diagnostic workload. The full scale contract controls acceptance.

The [first paired run](https://github.com/robelene112/redsquare-android/actions/runs/46050530338)
completes three cold launches and one warm-up per build. Reopening the same
channel preserves its earlier reading position in both builds. The
[second run](https://github.com/robelene112/redsquare-android/actions/runs/46052680500)
switches to an unrelated channel between timed scroll series. The newer build
completes all three series. The older build remains at Checking access on the
first switch. The diagnostic now rewinds the same conversation with real
swipes, then verifies the exact latest message before the next timed round.
The separate full workload continues to require real cross-channel navigation.

The [same-conversation comparison](https://github.com/robelene112/redsquare-android/actions/runs/46054929850)
completes both builds and matches all 827 observed warm frames to their native
render slices. The earlier build records 93 deadline misses among 407 observed
frames and four missing samples, a 23.60% bound. The current build records 84
misses among 420 observed frames and five missing samples, a 20.94% bound.
The highest observed cold frame is 1592.46ms in the first installation and
1152.91ms in the second. Existing local publication overlaps the slowest
recorded frame in every one of the six cold launches. The run measures this
overlap and leaves the effect of reducing it to a separate comparison.

The [forward avatar comparison](https://github.com/robelene112/redsquare-android/actions/runs/46052761473)
reduces the highest observed cold frame from 912.66ms to 584.73ms.
Its conservative warm deadline miss bound rises from 10.49% to 12.69%.
In the [reverse comparison](https://github.com/robelene112/redsquare-android/actions/runs/46055457426)
the raster records 960.20ms and 31.74%, and the normal renderer records
902.20ms and 33.93%. The change remains on its diagnostic branch.

The [read-marker comparison](https://github.com/robelene112/redsquare-android/actions/runs/46056132497)
updates the stored read marker and channel badge without reprojecting the
visible conversation. Its local read-marker operations take 44 to 58ms over
the three observed cold starts. The conservative warm bound falls from 10.99%
to 6.82% in that order. The [reverse comparison](https://github.com/robelene112/redsquare-android/actions/runs/46058849369)
records 14.01% with the change installed first and 8.37% with the original
installed second. The [same-source control](https://github.com/robelene112/redsquare-android/actions/runs/46060626141)
records 9.07% then 5.88% with unchanged app code and separate APK builds.
Use `paired:self` to reinstall the same APK and test APK within one comparison.
The [exact-APK control](https://github.com/robelene112/redsquare-android/actions/runs/46062271420)
records 8.32% then 7.55%. The highest observed cold frames are 923.59ms and
683.02ms even though both APK hashes and the authenticated dataset match.

The [short geometry calibration](https://github.com/robelene112/redsquare-android/actions/runs/46051921256)
matches the two stationary and all 13 moving frames to their geometry,
including the terminal frame, with a maximum unexplained displacement of
0.87px. The [original calibration](https://github.com/robelene112/redsquare-android/actions/runs/46050891550)
lost the end of its trace. The current calibration waits for two writes after
the terminal frame before stopping the trace.

The [next full run](https://github.com/robelene112/redsquare-android/actions/runs/46051707039)
records 124 misses among 752 observed warm frames and seven missing samples,
a 17.26% bound. Its longest recorded cold frame is 700.48ms. The signed crossed
arrival was received during a drag and applied 18ms after that drag ended.
The following swipe starts 65ms after application. The 233 retained moving
geometry samples independently reconcile to within 0.92px. The full crossing
now holds one continuous native drag through the receipt and rendered frame
instead of alternating separate swipes. The warm workload, time bounds and
2px geometry limit stay in place.

The [full read-marker variant](https://github.com/robelene112/redsquare-android/actions/runs/46058820341)
records 238 misses among 712 observed warm frames and six missing samples,
a 33.98% bound. The highest recorded cold frame is 1128.00ms. The signed
crossing succeeds during the continuous native drag with 0.95px of
unexplained movement. The first lifecycle launch brings the existing task
forward at its retained older reading position. The measured hot return now
uses the independently observed exact message link before asserting its body.
Both performance limits still block release.

The [Android 17 native badge journey](https://github.com/robelene112/redsquare-android/actions/runs/46061206503)
verifies the ordinary unread dot, personal count, acknowledgement on reading
and restoration of the Silent preference. The [Android 10 variant journey](https://github.com/robelene112/redsquare-android/actions/runs/46061206570)
stops earlier on the moderation placeholder. The host removes the message,
while the device still displays the pending change at the deadline.
The [Android 10 control](https://github.com/robelene112/redsquare-android/actions/runs/46063585040)
passes all three native overlay, pin and unread cases on the current product
source. The read-marker variant remains on its diagnostic branch.

The [full baseline retest](https://github.com/robelene112/redsquare-android/actions/runs/46065765740)
passes 100 foreground and stopped-polling cycles with the exact linked message
visible on return. All seven geometry windows match the native frame tokens.
The signed arrival during the drag moves visible rows by at most 0.88px beyond
consumed scroll. Reaction feedback reaches 44.34ms at p95 and final retained
Java and native heap both fall from the initial settled samples. The frozen
frame limits still fail. Of 789 warm frames, 71 miss the deadline and six are
absent from retained samples, a conservative 9.76% bound. The slowest cold
frame reaches 707.15ms.

The [native scheduler diagnostic](https://github.com/robelene112/redsquare-android/actions/runs/46066531555)
joins HWUI frame tokens and process IDs from two fresh installs of identical
APK bytes. The warm miss bounds differ at 12.32% and 7.13%. On the first
installation, two cold render intervals spend 181ms and 284ms ready to run
while waiting for CPU time. The guest also runs app and Android system work
in those intervals. The scheduler recording uses the smaller diagnostic data.

The [batched metadata comparison](https://github.com/robelene112/redsquare-android/actions/runs/46067049982)
measures a 3.73% warm miss bound in the second install. In the
[reverse order](https://github.com/robelene112/redsquare-android/actions/runs/46067049906)
the same change measures 7.54% in the first install. The review found that an
unreadable old edit could interrupt the deleted-message placeholder during
prefetch. Source `f2f5c5142` checks row visibility before prefetch and falls
back to ordinary point reads after a batch failure. A signed service test
injects an unreadable old edit and verifies the corrected placeholder.
Native encrypted storage on Android 10 and conversation overlays on Android 17
pass on the corrected source. The native viewport suites complete eight Android 10
and six Android 17 configurations on that source. [Storage](https://github.com/robelene112/redsquare-android/actions/runs/46070182392),
[overlays](https://github.com/robelene112/redsquare-android/actions/runs/46070182425),
[Android 10 viewports](https://github.com/robelene112/redsquare-android/actions/runs/46074584590),
[Android 17 viewports](https://github.com/robelene112/redsquare-android/actions/runs/46074584524).

The original batch scale run records a 47.15% warm miss bound and a 1,021.88ms
cold maximum. The corrected batch records 16.10% and 840.47ms. Both complete
all 100 lifecycle cycles and the crossed signed arrival with under 1px of
unexplained movement. Both exceed the frozen frame limits. [Original batch](https://github.com/robelene112/redsquare-android/actions/runs/46069132792),
[corrected batch](https://github.com/robelene112/redsquare-android/actions/runs/46070384379).

The corrected batch fails the Android 10 composer image-removal fault fixture
at 320dp and 130% text in dark mode. The screen retains the image and caption.
A text recovery warning appears while the image action is below the visible
viewport. Candidate `438a5f439` schedules a text checkpoint only when newer
text differs from the verified saved draft. The native removal case asserts the
image error and the absence of a misleading text recovery warning. [Android 10 catalogue](https://github.com/robelene112/redsquare-android/actions/runs/46071882786).

Both native image-removal retests pass in light and dark mode. The focused
process runs independently confirm that the app recovers retained captions
and other unfinished text after an Android process stop. [Android 10 image removal](https://github.com/robelene112/redsquare-android/actions/runs/46076359229),
[Android 17 image removal](https://github.com/robelene112/redsquare-android/actions/runs/46076359327),
[Android 10 process recovery](https://github.com/robelene112/redsquare-android/actions/runs/46076359517),
[Android 17 process recovery](https://github.com/robelene112/redsquare-android/actions/runs/46076359368).

A four-install comparison on one Android instance alternates the previous
product and the corrected batch in both orders. The original APK records
15.26% and 12.01%, and the batched APK records 11.45% and 7.78%. All four
short diagnostic runs exceed the full contract's 5% warm limit. [Balanced comparison](https://github.com/robelene112/redsquare-android/actions/runs/46075617939).

Source review found a race in the combined channel projection. A signed access
change could leave a stale Search filter eligible for publication. The first guard
introduced a denied-thread fallback and could hold the navigation lock while
waiting for storage. Those revisions stay on diagnostic branches. Candidate
`5b7418f38` retains the original Search and exact-link access checks and the
verified composer fix. It invalidates search when temporary handover access
changes and reads the selected channel without rebuilding the Space. The 13
focused signed service cases pass locally. Full verification remains open.

The full combined-projection experiment records 19.48% warm misses and a
805.02ms cold maximum. It completes all 100 lifecycle cycles, retains the
crossed reading position to 0.99px and measures 52.59ms at p95 for local
reaction feedback. Both frame limits still block release. [Full measurement](https://github.com/robelene112/redsquare-android/actions/runs/46077386435).

In the four-install receipt comparison, the two reference APK installs record
16.93% and 13.49% warm misses. The batched installs record 12.53% and 9.63%.
The experiment that disables the reaction row's size animation records 8.84%
and 7.12%, with reference results of 11.76% and 7.59%. All samples exceed the
5% limit. The reaction animation remains in the candidate. [Receipt comparison](https://github.com/robelene112/redsquare-android/actions/runs/46079965991),
[reaction layout comparison](https://github.com/robelene112/redsquare-android/actions/runs/46080202577).

In candidate `8033c266`, Search clears its previous result scope when a signed
access change arrives. It builds new filter choices from the local store while
unrelated network reads can still be pending. The revised ordered receipt
batch uses the caller's SQLite transaction and can return pages larger than
the memo budget. Twenty focused JVM cases pass, including a held unrelated
reply, an offline read from reopened SQLite, large receipt ordering and the
point-read fallback after a bulk lookup failure. Native and scale tests for
this source remain open.

The [Android 17 Wallet run](https://github.com/robelene112/redsquare-android/actions/runs/46078115552)
retains a queued private message across two attempts. Its loopback server
observes two socket upgrades without recording the wallet handshake before
the worker retries. A focused comparison is checking the local signed-handshake
write boundary. The failed parent supplies no complete regression acceptance.

Frozen run 40dce8a3c records 26.16% warm misses and a 1,062ms cold frame.
Bounded Compose prefetch at 924cbba1e records 8.71% warm misses, an 850ms cold
frame and a 969ms full-trace maximum. Both exceed the 5% and 700ms limits.
The latter records 48.36ms p95 reaction feedback, 0.86px of unexplained anchor
displacement and 100 foreground and 100 stopped cycles. Its cold trace shows
shader compilation and buffer submission during the emulator's first draw.
In the warm scroll, the main thread spends a mean 8.74ms on observed missed
frames and 4.04ms on frames within budget across all 804 matched samples.
The separate four-install comparison shows a repeatable warm-scroll benefit
from prefetch. Android reports ART verify mode in all four installations.
[First frozen run](https://github.com/robelene112/redsquare-android/actions/runs/46179268908),
[Prefetch frozen run](https://github.com/robelene112/redsquare-android/actions/runs/46185386408),
[Four-install comparison](https://github.com/robelene112/redsquare-android/actions/runs/46183230295).

The full Android 17 run at 40dce8a3c provides all 923 catalogue identities and
280 native archive paths. The matching Android 10 Wallet partition retained
the imported identity and found a blank focused parent window. The combined
candidate passes all seven wallet import checks on each Android version,
including visibility of the original Activity and its settled keyboard insets.
Its prefetch starts active author discovery only when a message enters the
measured viewport. The frozen scale and complete regressions remain the next
release checkpoint. [Full Android 17](https://github.com/robelene112/redsquare-android/actions/runs/46179374233),
[Android 10 wallet](https://github.com/robelene112/redsquare-android/actions/runs/46188211675),
[Android 17 wallet](https://github.com/robelene112/redsquare-android/actions/runs/46188211684),
[Candidate scale](https://github.com/robelene112/redsquare-android/actions/runs/46188211685).

The [compact exact-reply run](https://github.com/robelene112/redsquare-android/actions/runs/45669562341)
confirms that both lines of the reply body fit the 320dp conversation at
200% text. The native proof opens the actual Android notification and the
cold scoped link. [The visual matrix](evidence/ticket147/native-visual-matrix.md)
records the original prototype comparisons and the remaining native checks.
The prototype banner was removed from the functional overview. The empty
state is now based on actual memberships.

The small [profileable calibration](https://github.com/robelene112/redsquare-android/actions/runs/45673875882)
imports 295 encrypted local rows from signed fixture data, cold-starts a
different Android process, opens the real channel and checks the independent
service. The [full scale run](https://github.com/robelene112/redsquare-android/actions/runs/45675758153)
uses the [frozen measurement contract](quality/SPACES_SCALE_CONTRACT.json).
The calibration supplies no performance pass. [Android 10](https://github.com/robelene112/redsquare-android/actions/runs/45673004957)
and [Android 17](https://github.com/robelene112/redsquare-android/actions/runs/45673004523)
complete the protected Chat journey against the owned service.

The [Android 10](https://github.com/robelene112/redsquare-android/actions/runs/45670381166)
and [Android 17](https://github.com/robelene112/redsquare-android/actions/runs/45670381106)
integrated Chat partitions reproduced the missing New chat action at 200% text.
The compact layout now places it next to Groups. Fresh targeted checks are
running before the final complete catalogue. The original discovery runs also
remain failed. At the failure the public channel was readable and showed an
independently accepted newer reply. The fresh test explicitly opens the
earlier saved fixture message and retains the original membership and pixel
checks. The original failures supply no acceptance.

The [first full scale run](https://github.com/robelene112/redsquare-android/actions/runs/45675758153)
authenticated 608,701 local cache rows. Cold launch exceeded the existing
opening deadline at “Checking access”. The product prioritizes the selected
Space, rotates other membership refreshes in bounded batches, and reuses the
Android Keystore handle within each local transaction. [The second full run](https://github.com/robelene112/redsquare-android/actions/runs/45681925461)
also timed out before scroll measurement. The service received four authenticated
reads. The native log measured 11.542s for the initial inventory and 9.131s for
another complete projection immediately before selecting the exact route.
The route now projects only its authorized channel. Background synchronization
uses the stored community IDs and projects the full list when it is needed.
[The third full run](https://github.com/robelene112/redsquare-android/actions/runs/45687551951)
opened the actual latest signed record, number 10,000, in both cold processes.
The second exact route projection took 1.220s on Android. The run still failed
before measuring scroll. Its Python observer treated the real visible XML leaf
as false because it had no child nodes. The observer now distinguishes a found
element from an absent result. Reaction taps update the affected row directly
from the durable transaction.
[The fourth full run](https://github.com/robelene112/redsquare-android/actions/runs/45694129054)
again displayed signed record 10,000 in the native view, then stopped when
the Perfetto command exited with status 1 before the warm measurements. The
observer had passed a file in `/data/local/tmp` and omitted the command's
stderr. The next run sends the configuration over stdin, waits for the trace
producers and retains the diagnostics and APK receipt if measurement stops.
The rerun uses the frozen workload and thresholds.
[Perfetto Android trace instructions](https://perfetto.dev/docs/learning-more/android)
A [fifth run](https://github.com/robelene112/redsquare-android/actions/runs/45699480323)
recorded both cold routes and the actual mixed image, document and audio
library. Its warm return stopped with the Library still selected. The native
log identified two Spaces accounts in the same process after Android created
another launcher Activity. The launcher now receives new links in its
existing top Activity, and duplicate lifecycle notifications reuse one
polling session. The retained trace also exposed native heap buffer overruns.
The next trace uses a larger heap sampler buffer, explicit process metadata
and checks the full timeline against the original ceiling.
[Android activity launch modes](https://developer.android.com/guide/components/activities/tasks-and-back-stack)
The trace's app surface contains 2,139 completed frames. Two cold frames
exceeded the 700ms ceiling from their expected timeline start. The slowest
took 945ms, during startup composition and shader compilation before the
Spaces account was available. A cold exact link now opens a lightweight
access-check screen and loads the requested channel before projecting the
full community list. The next same-environment cold measurement will
determine the effect.
A separate one-core JVM probe on a
disposable copy of the full fixture read the 100 registered IDs in 113ms.
The selected-channel projection took 1.042s and the full projection took
5.715s, with the same 50 rendered records returned by each. These local
measurements exclude Android Keystore and drawing.

The [Android 10](https://github.com/robelene112/redsquare-android/actions/runs/45677967252)
and [Android 17](https://github.com/robelene112/redsquare-android/actions/runs/45677967232)
keyboard cases both pass after the compact Chat action change. Files,
articles and rooms also have separate complete native journeys on both
versions. The original broad Android 17 quote observer timed out waiting
for the composer title while checking cold reconciliation. The original broad
Android 10 wallet observer opened the legacy beta's update page while trying
to tap Wallet. Both runs remain failed. Tighter observers preserve the
submission/identity checks and retain the original captures. The isolated
[Android 17 quote recovery](https://github.com/robelene112/redsquare-android/actions/runs/45685173322)
and [Android 17 release tail](https://github.com/robelene112/redsquare-android/actions/runs/45682643738)
complete on their recorded sources. The [Android 10 release tail](https://github.com/robelene112/redsquare-android/actions/runs/45682644254)
stopped at emulator provisioning before running the wallet check. Discovery and
membership pass on [Android 10](https://github.com/robelene112/redsquare-android/actions/runs/45683428876)
and [Android 17](https://github.com/robelene112/redsquare-android/actions/runs/45683428889).
On the new scoped projection, the complete protected Chat journey passes on
[Android 10](https://github.com/robelene112/redsquare-android/actions/runs/45687552792)
and [Android 17](https://github.com/robelene112/redsquare-android/actions/runs/45687552619).
The real notification and cold exact destination pass on
[Android 10](https://github.com/robelene112/redsquare-android/actions/runs/45687552402)
and [Android 17](https://github.com/robelene112/redsquare-android/actions/runs/45687552105).
The retried legacy [Android 10 release tail](https://github.com/robelene112/redsquare-android/actions/runs/45686974081)
also passes. Both broad Chat partitions at the earlier integration source
stopped while expecting the previous “Encrypted” label. The captured private
conversation displays “Legacy encrypted chat” above the keyboard. The tests
now require that exact visible privacy status on the legacy route.

The first crossed landscape room check on Android 10 reached Red Square with
an active call. The wallet reminder and app header left the floating New post
control clipped below its full target. Short windows now dock the existing
action in the navigation row. After the button became reachable, both Android
versions showed the new post screen with no room for its editor. Compact
writing now gives that space to the editor and keeps one row of actions.
The [Android 10](https://github.com/robelene112/redsquare-android/actions/runs/45692971966)
and [Android 17](https://github.com/robelene112/redsquare-android/actions/runs/45692969315)
journeys reached the editor and attached an image. With the real keyboard
visible, the second capture still showed the remaining editor space consumed
by the action row. Hiding the toolbar allowed the full Android 10 exercise.
Cleanup then failed because Android rewrote the previously unset font setting
to its default 1.0. On Android 17 the keyboard's font-size notice left one
48dp row and kept the editor out of view. Original outcomes and captures are in
[Android 10](https://github.com/robelene112/redsquare-android/actions/runs/45695831329)
and [Android 17](https://github.com/robelene112/redsquare-android/actions/runs/45695831280).
The editor and call actions now share that row. The new native checks on
[Android 10](https://github.com/robelene112/redsquare-android/actions/runs/45699144527)
and [Android 17](https://github.com/robelene112/redsquare-android/actions/runs/45699144348)
measure all four targets and retain the original signed session and attachment checks.
The next checks include Send and the accessible editor label in
[Android 10](https://github.com/robelene112/redsquare-android/actions/runs/45705007972)
and [Android 17](https://github.com/robelene112/redsquare-android/actions/runs/45705007969).
Both completed on the recorded source. The Android 17 settled capture showed
part of a wrapped line at 200% text. The editor now measures the number of
complete lines that fit and lets the native field scroll the remaining draft.

The invitation sheet survives confirmation and clipboard copy on
[Android 10](https://github.com/robelene112/redsquare-android/actions/runs/45697805959)
and [Android 17](https://github.com/robelene112/redsquare-android/actions/runs/45697806104).
The Android 17 recording decodes 427 ordered frames and shows the same sheet
progressing from confirmation to copy. The signed expiry crossing completes
on [Android 10](https://github.com/robelene112/redsquare-android/actions/runs/45702935784)
and [Android 17](https://github.com/robelene112/redsquare-android/actions/runs/45702936102).
The UI disables Join after the rejection and the independent service confirms
that the wallet did not become a member.

All eight [Android 10 native viewports](https://github.com/robelene112/redsquare-android/actions/runs/45689003144)
pass, including protected wallet recovery from a backup without message keys
in the 600dp landscape case. The real pre-confirmation screenshot shows the
missing-keys notice and disabled restore action. The eight viewport movies and
the separate recovery movie decoded with ordered native presentation timestamps.
All six [Android 17 native viewports](https://github.com/robelene112/redsquare-android/actions/runs/45691984919)
pass on the fixed-display-rotation observer. The captures exposed a remaining
visual issue at 200% with a system keyboard notice. The earlier test checked
the accessible target and draft while the text itself was clipped. The
corrected [Android 10](https://github.com/robelene112/redsquare-android/actions/runs/45695431019)
and [Android 17](https://github.com/robelene112/redsquare-android/actions/runs/45695431485)
captures show the written draft with the keyboard present. Both reruns pass
the stricter check for a 48dp editor and bottom-tab targets.

[Android 10 TalkBack](https://github.com/robelene112/redsquare-android/actions/runs/45692969642)
completes grouped replies, the storage controls and the quiet room controls
with actual speech. In the Android 17 run, the engine produced and completed
the Unmute narration after the reader queued the system call announcement.
The [new Android 17 run](https://github.com/robelene112/redsquare-android/actions/runs/45695830858)
passes the audio and completion requirements.

Signed upgrades from 139 and 142 and the ordinary clean install still
require the exact release APK. The established 139 and 142 public downloads
match their recorded full-body hashes. A dedicated signed instrumentation APK
is prepared locally. The complete regression reruns on the new projection
source for [Android 10](https://github.com/robelene112/redsquare-android/actions/runs/45688288738)
and [Android 17](https://github.com/robelene112/redsquare-android/actions/runs/45688289388).
The final visual, integrated regression, scale, migration and release review
gates remain in #147. Ordinary beta142 is still current.

The [integrated Android 17 run](https://github.com/robelene112/redsquare-android/actions/runs/45700136594)
recorded focus moving from Red Square to Spaces with one D-pad press.
The older observer still expected Stack directly below Red Square. The new
observer checks both Spaces and Stack in order, preserves the five-second
action deadlines, and verifies Escape returns focus to Red Square's controls.
The original Chat partition remains failed. The Android 10 Chat partition of
[the next source run](https://github.com/robelene112/redsquare-android/actions/runs/45702935713)
stopped during dependency resolution after Maven Central returned HTTP 429.
The complete source reruns use the alternate configured runner pool on
[Android 10](https://github.com/robelene112/redsquare-android/actions/runs/45708852886)
and [Android 17](https://github.com/robelene112/redsquare-android/actions/runs/45708853241).

The new early access path opens the precise notification and cold external
reply in [Android 10](https://github.com/robelene112/redsquare-android/actions/runs/45706147784)
and [Android 17](https://github.com/robelene112/redsquare-android/actions/runs/45706147653).
These focused runs verify the requested route and real notification. The
[profileable scale run](https://github.com/robelene112/redsquare-android/actions/runs/45705007818)
uses the earlier task-lifecycle source. It opens the signed 10,000th record, the
mixed-media library and the warm channel in the same Activity. The service
accepts the independent off-screen reply, but no selected-channel content page
returns it before the warm-up deadline. The original result remains failed.
The raw trace also records a 1496ms cold frame including its expected start,
and the four warm-up swipes miss 50–67% of their observed frame budgets.
The new authenticated client regression proves the write cursor remained at
zero after two contiguous accepted sends. The fix advances it only one occupied
slot at a time and preserves an independently written reply in a gap.

The before-fix signed-service test observed cursor 0 where 2 was required.
The fix passes all 31 tests in the client and message-thread classes. The
[next frozen workload](https://github.com/robelene112/redsquare-android/actions/runs/45713058150)
uses that fix and the early Spaces access screen. The
[paired workload](https://github.com/robelene112/redsquare-android/actions/runs/45714810461)
also keeps transient scroll offsets out of the whole-screen StateFlow and
defers the full community projection during channel read updates.
Both preserve the same workload, runner, deadlines and frame budgets.

The paired workload completed the warm-up, five measured iterations and all
100 lifecycle switches on the same account. The independently accepted reply
left the visible signed record and its bounds in place. It still failed the
frozen performance gate. The five local reaction commits had a 1528ms p95,
6.50% of matched warm scroll frames missed their real budget, 33 framework frame
records were unmatched or incomplete, and Perfetto retained a 905ms cold frame.
The two longest cold frames coincided with the first Compose measure, recording
and Skia shader work. The framework dump also showed completed frames counted
after a reset whose intended vsync preceded that reset, plus still-rendering
rows whose completion field belonged to an earlier buffer entry.

The next measurement retains all five durable reaction commits and independent
signed acceptances and independently records the first drawn user feedback.
The picker and existing reaction chip show a pending state until the local
operation completes. A direct cold link holds the lightweight opening view until
the signed destination or its recovery action can render. Warm frame capture
keeps the real deadline of queued frames drawn after a reset and preserves all
raw snapshots while bounded retries let in-flight frames settle. The same
thresholds, whole-trace maximum and independent effects remain release gates.

The inherited complete chats on [Android 10](https://github.com/robelene112/redsquare-android/actions/runs/45718081781)
and [Android 17](https://github.com/robelene112/redsquare-android/actions/runs/45718081787)
reached the actual keyboard and physical Send targets. Five private methods
per SDK then expected the former privacy label. All ten original UI trees show
the current legacy-encryption label below the status bar, and the five group
cases on each SDK passed. The observer now selects the legacy label for that
route while retaining the privacy geometry, IME, history, Send and independently
received result. Both original Chat partitions remain failed.

The same parents reproduced loss of a filled user report after Activity
recreation. The report draft now lives with its retained profile session and
the original test checks that entry succeeds before recreating the Activity.
The focused oversized photo and cached revision checks pass on both SDKs at
`2fd263336`, including the Android 17 original photo deadline.

The [next full scale trace](https://github.com/robelene112/redsquare-android/actions/runs/45719465413)
also finished all five measured trials and 100 foreground and idle switches.
The exact visible anchor stayed fixed. The frame maximum dropped to 731ms, the
first sampled warm miss rate was 5.12%, and original GfxInfo snapshots retained
36 incomplete or unmatched rows. Re-reading those same snapshots with the
correct frame-start boundary yields 5.56% and 25 still missing. The durable
reaction frame p95 was 1740ms. This source predates the visible Saving reaction
state and the deferred cold opening view. Its result stays failed. The
[updated source](https://github.com/robelene112/redsquare-android/actions/runs/45725543910)
and the [isolated background-priority experiment](https://github.com/robelene112/redsquare-android/actions/runs/45729001512)
use the same fixture, bounds and actual frame thresholds.

Signed candidate 0.1.145 from `19cf1a039` is staged for installation proof.
The full immutable public download has 111737253 bytes and SHA256
`df1ee061cb47e2d8908d78812ee3ec8308ae34f3961b0f724241534e555937a8`.
It matches the local release APK, ordinary application identity and certificate.
The ordinary page's manifest still selects 0.1.142. The next complete [Android 10](https://github.com/robelene112/redsquare-android/actions/runs/45728608885)
and [Android 17](https://github.com/robelene112/redsquare-android/actions/runs/45728609610)
parents use the frozen [inherited catalogue plus native Spaces additions](evidence/ticket147/native-regression-contract.json).
The signed product and those parents differ only in test and evidence files.

The edited report passed the complete focused publisher route on
[Android 10](https://github.com/robelene112/redsquare-android/actions/runs/45726021291)
and [Android 17](https://github.com/robelene112/redsquare-android/actions/runs/45726021113).
The next [Android 17 photo-page run](https://github.com/robelene112/redsquare-android/actions/runs/45726021225)
found a distinct heap failure. Its 192MiB app process ran out of space while
converting a bounded cache to a whole string and parsing its large row values.
The cache now reads the same JSON incrementally. It also reuses the exact
envelope object already retained by each verified post. A constrained JVM
reproduced the old allocation failure and read all 16 large cached values with
the streaming parser. Wrong-typed entries, trailing data and row limits were
checked separately. The native [Android 10](https://github.com/robelene112/redsquare-android/actions/runs/45729490890)
and [Android 17](https://github.com/robelene112/redsquare-android/actions/runs/45729490494)
photo results for the change are pending. Candidate 145 remains an installation
checkpoint for the earlier signed source.

The protected Chat journeys on [Android 10](https://github.com/robelene112/redsquare-android/actions/runs/45727410644)
and [Android 17](https://github.com/robelene112/redsquare-android/actions/runs/45727411114)
join the addressed chat, read the independent encrypted message and deliver the
native encrypted original to the remote test peer. Both then lose the selected
conversation after returning from Spaces, before the durable process checkpoint.
The protected route and its selected conversation now belong to the same wallet
and node scoped navigation owner as direct and group Chat. Reopening selects the
actual conversation, so its encrypted local draft can load. [Android 10](https://github.com/robelene112/redsquare-android/actions/runs/45731989835)
and [Android 17](https://github.com/robelene112/redsquare-android/actions/runs/45731989963)
retain the same process, content and time goals and require the restored title.

Signed 145 passed actual clean launch and in-place updates from 139 on
[Android 10](https://github.com/robelene112/redsquare-android/actions/runs/45728439532)
and [Android 17](https://github.com/robelene112/redsquare-android/actions/runs/45728439182),
and from 142 on [Android 10](https://github.com/robelene112/redsquare-android/actions/runs/45728439404)
and [Android 17](https://github.com/robelene112/redsquare-android/actions/runs/45728439625).
Each receipt includes the exact binary and the ordinary wallet/draft and module
continuity observations. Those checks apply to candidate 145 only. The whole
prospective SDK parents were superseded while queued by the incremental cache
reader runs on [Android 10](https://github.com/robelene112/redsquare-android/actions/runs/45730662196)
and [Android 17](https://github.com/robelene112/redsquare-android/actions/runs/45730662545).

The [updated timed-source attempt](https://github.com/robelene112/redsquare-android/actions/runs/45725543910)
reached the 40-minute Android Keystore import bound during fixture provisioning.
It observed no timed application frames. The [next full attempt](https://github.com/robelene112/redsquare-android/actions/runs/45733560721)
keeps output on setup failure, reports progress for each 8192 encrypted rows
and compares the imported row count with the independently counted source
database. The premeasurement import ceiling is 50 minutes. The fixture hash,
KVM device, measured paths, frame/tap/anchor limits and app deadlines stay fixed.
The corresponding [short calibration](https://github.com/robelene112/redsquare-android/actions/runs/45733560749)
covers setup only.

Both incremental photo catalogue reruns pass at `f803f2025`. The original
Android 17 larger-row and cached-revision checks also pass. The protected Chat
reruns at `c2db16d81` complete on both SDKs, with the same draft and original
selected after changing module. A fresh Android process reconciles the same
independently received encrypted original and sends a separate screen-tapped
message. Android 10 records PID 3537 to 6146. The native scale calibration
independently counts and imports all 295 rows of its signed smoke fixture.

Signed 0.1.147 is the current staged candidate at `858cee25f`.
Its 111737253-byte public body equals the signed local APK, with SHA256
`872b38c71b8c07120a09e7d28c1bce8889b23eb4660c8c4c7032972d5e3d2432`, the
ordinary package and established certificate. The latest public manifest
reports 0.1.142. The exact candidate has fresh complete parents on
[Android 10](https://github.com/robelene112/redsquare-android/actions/runs/45734872206)
and [Android 17](https://github.com/robelene112/redsquare-android/actions/runs/45734872222).
Clean and signed upgrade checks are running from 139 on
[Android 10](https://github.com/robelene112/redsquare-android/actions/runs/45735512924)
and [Android 17](https://github.com/robelene112/redsquare-android/actions/runs/45735513266),
and from 142 on [Android 10](https://github.com/robelene112/redsquare-android/actions/runs/45735513523)
and [Android 17](https://github.com/robelene112/redsquare-android/actions/runs/45735512863).

Independent review of `858cee25f` found that a temporary native Home transition
could retire an in-flight cold link. It also found gaps in the evidence for
transient anchor loss, complete timing coverage and baseline comparison.
Polling now pauses on Home and retires navigation on an actual screen detach.
The cold route holds the original link through a terminal projection. The
exact destination test on [Android 10](https://github.com/robelene112/redsquare-android/actions/runs/45736801159)
and [Android 17](https://github.com/robelene112/redsquare-android/actions/runs/45736800933)
holds the signed read across the actual Home transition and checks the same
reply text, original scope and resumed entry. Candidate 147 is a
staged signed checkpoint for the source before these corrections.

The isolated [scroll-priority run](https://github.com/robelene112/redsquare-android/actions/runs/45729001512)
recorded 66.07ms first-feedback p95 and 4.07% matched warm budget misses.
Durable reaction p95 was 2313.25ms. The 718.27ms native maximum, an incomplete
individual frame buffer and the earlier anchor observer leave it failed.
Replaying its exact raw framework snapshots gives eight unaccounted warm
completions among 1582 frames. The next full run records the cumulative HWUI
duration histogram for every stage, counts missing warm timings against the
miss bound, and matches known frame IDs against Perfetto. The anchor probe
registers each committed Activity frame during the arrival and verifies the
same signed reply from local state. It sees a removed row as missing.
The [short observer calibration](https://github.com/robelene112/redsquare-android/actions/runs/45737812120)
and [next full run](https://github.com/robelene112/redsquare-android/actions/runs/45737813911)
include the new data collection. The required fixture, app deadlines and
performance thresholds remain fixed.

The first held-Home Android journeys render their correct reply on both SDKs.
Their host verdict fails because the app evidence writer drops the held ID.
At `b1d8426b4` both native journeys additionally render the exact scoped reply
after the Activity is recreated. They stop at the old Back input check. The
subsequent sources give the cold screen an explicit Cancel action, retire warm
destination sheets when dismissed, and retain the scoped previous conversation
through recreation. The independently authenticated read IDs must also rule
out an extra request after warm Back or Home. Both `0393e92c5` catch-up attempts
stop when the test sees two community nodes, including one inside the closed
drawer. The resumed tests choose the on-screen row on
[Android 10](https://github.com/robelene112/redsquare-android/actions/runs/45745126565)
and [Android 17](https://github.com/robelene112/redsquare-android/actions/runs/45745126605).
Their source delta is restricted to that native test selector.

The `bb78346a9` [complete scale attempt](https://github.com/robelene112/redsquare-android/actions/runs/45733560721)
records 681.998ms maximum native frame, 84.67ms first-feedback p95 and 5.959%
matched warm budget misses. It fails the frozen timing checks. The revised
observer compares each anchor to presented Android vsync IDs, reconciles the
exact warm populations and re-scores the recorded baseline with the same
parser. The additive crossed case holds an independently accepted reply on
the wire until the native list is scrolling, then checks receipt, local
application and visible row continuity. The frozen workload has the same
digest. Current [observer calibration](https://github.com/robelene112/redsquare-android/actions/runs/45742547657)
and [full scale run](https://github.com/robelene112/redsquare-android/actions/runs/45743187265)
are pending. The preceding short trace attempt failed while Maven Central
returned HTTP 429, before a device was started.

Signed 0.1.147 passed clean install and in-place upgrade from both earlier
versions on both SDKs. It is superseded. Version 0.1.148 was signed locally
before the latest navigation changes. The current staged package is
0.1.149 at `0393e92c5694f556cd6b038a6bb59170019d70fc`. Its complete
111770021-byte download equals the locally signed ordinary APK and carries
SHA256 `61186e02bd2c8431791727fe02ac4cd11523a5dadbd83be8a72850f9cb3b583c`
and the established certificate. The public latest manifest remains 0.1.142.
[Android 10](https://github.com/robelene112/redsquare-android/actions/runs/45743167521)
and [Android 17](https://github.com/robelene112/redsquare-android/actions/runs/45743165861)
have exact complete runs pending. The signed continuity checks for 149 are
separately dispatched from 139 on
[Android 10](https://github.com/robelene112/redsquare-android/actions/runs/45745126474)
and [Android 17](https://github.com/robelene112/redsquare-android/actions/runs/45745126576),
and from 142 on [Android 10](https://github.com/robelene112/redsquare-android/actions/runs/45745126432)
and [Android 17](https://github.com/robelene112/redsquare-android/actions/runs/45745126431).

The complete catalogues at `858cee25f` passed on
[Android 10](https://github.com/robelene112/redsquare-android/actions/runs/45734872206)
and [Android 17](https://github.com/robelene112/redsquare-android/actions/runs/45734872222).
The catalogue comparison of each single parent found 922 and 923 case
identities, respectively, with no missing or extra cases or archive aliases.
The earlier 149 candidate passed three signed checks. Its remaining Android 17
upgrade from 139 was cancelled when changes to destination restoration
superseded it. The beta is still 0.1.142. The complete reruns for `58ae05391`
are [Android 10](https://github.com/robelene112/redsquare-android/actions/runs/45747373385)
and [Android 17](https://github.com/robelene112/redsquare-android/actions/runs/45747373412).

The [14th scale attempt](https://github.com/robelene112/redsquare-android/actions/runs/45740617065)
recorded a 772.886ms cold frame. Compose measure and the first render-thread
shader work dominated that frame. The closed channel selector now composes its
rows only when the sheet moves onscreen. A
[new scale attempt](https://github.com/robelene112/redsquare-android/actions/runs/45747243869)
uses the frozen workload. The paired
[Android 10](https://github.com/robelene112/redsquare-android/actions/runs/45747243789)
and [Android 17](https://github.com/robelene112/redsquare-android/actions/runs/45747243991)
native viewport runs include the actual swipe to open the selector. The
[short diagnostic](https://github.com/robelene112/redsquare-android/actions/runs/45746333576)
used a 320-pixel display with the 824-pixel gesture coordinates and ended
before the terminal surface frame was written. Its
[replacement](https://github.com/robelene112/redsquare-android/actions/runs/45748224910)
uses the scale viewport, starts a fresh Activity under the trace and awaits
the final file write. The short runs supply no timing qualification.

The [warm-link regression](https://github.com/robelene112/redsquare-android/actions/runs/45746333670)
opened the real Android notification and returned to Activity. It later
timed out opening a shared link while an unrelated thread was visible. The
[Android 10](https://github.com/robelene112/redsquare-android/actions/runs/45748327194)
and [Android 17](https://github.com/robelene112/redsquare-android/actions/runs/45748327409)
diagnostics record Android's Activity delivery, the application guard and
the independently held signed read separately. The original run is retained.

[Android's captured launch](https://github.com/robelene112/redsquare-android/actions/runs/45748327194)
showed that UiAutomation passed the single quote in the test command as part
of the URI. Without those quotes the [Android 10 journey](https://github.com/robelene112/redsquare-android/actions/runs/45749957302)
opens the exact reply and restores the original thread after warm Back and
recreation. The [matching Android 17 run](https://github.com/robelene112/redsquare-android/actions/runs/45749957439)
captured a normal thread at 200% text with only the reply's footer visible.
The compact initial viewport now brings the most recent reply body into view.
The review also restored the pending exact route across Retry, retires it when
the user leaves via the thread header or a pinned message, and retains Android
Back during drawer entry. A visible Close control uses a 48dp target.

The [15th scale attempt](https://github.com/robelene112/redsquare-android/actions/runs/45743187265)
completed all six scroll trials and all 100 lifecycle cycles. Its observed
first feedback p95 was 66.66ms and the conservative warm miss bound was 3.45%.
The raw trace still has a 703.476ms cold frame. The original offline parser
timed out. A replay over the same raw input completed in 28.884s after
materializing the relevant frame and anchor sets. The
[17th scale attempt](https://github.com/robelene112/redsquare-android/actions/runs/45747243869)
still failed the original performance criteria. Its slowest cold frame was
1163.44ms, with render-thread shader compilation and queueing. Its original
scroll observer also paired pending input with geometry from before Compose
finished placing rows. The [updated small capture](https://github.com/robelene112/redsquare-android/actions/runs/45752307658)
observed 23 moving frames with less than one pixel of unexplained drift,
but its trace file ended before the terminal frame was written. The
[fresh calibration](https://github.com/robelene112/redsquare-android/actions/runs/45753375461)
requires a file write after that terminal observation. The
[18th full workload](https://github.com/robelene112/redsquare-android/actions/runs/45753375523)
uses the original frozen frame and time budgets.

The exact signed 0.1.143 candidate from `8928b2e4a` was staged before these
corrections. The full public 111720869-byte download matches the retained APK,
notes, application identity and established certificate. Clean installation,
cold recovery and signed in-place upgrades pass from 139 on
[Android 10](https://github.com/robelene112/redsquare-android/actions/runs/45711946374)
and [Android 17](https://github.com/robelene112/redsquare-android/actions/runs/45711946802),
and from 142 on
[Android 10](https://github.com/robelene112/redsquare-android/actions/runs/45711946712)
and [Android 17](https://github.com/robelene112/redsquare-android/actions/runs/45711946774).
The observers retain the ordinary wallet identity, draft, selected node and
cached work, along with the same retained Fileshare and interrupted module
history. The candidate is a checkpoint for that source. The ordinary release
page still serves 0.1.142.

The [Android 10 Social partition](https://github.com/robelene112/redsquare-android/actions/runs/45708852886)
reaches all eight photo posts and records five oversized archive callbacks
against the inherited maximum of four. The wire evidence shows two startup
queries with limit 20, 30ms apart on the same connection, followed by the
existing recovery queries. The failure remains open while the isolated
[launch-owner diagnostic](https://github.com/robelene112/redsquare-android/actions/runs/45714718193)
retains the native policy, effect and criteria timestamps. No observer limit
or request assertion changed.

Both complete Chat partitions reach the native audio/video and End call
checks before failing at return to the unsent private conversation on
[Android 10](https://github.com/robelene112/redsquare-android/actions/runs/45708852886)
and [Android 17](https://github.com/robelene112/redsquare-android/actions/runs/45708853241).
Both Wallet partitions similarly open the genuine linked Store listing and
return to the Chat contact list. The saved Red Square route now owns the direct
contact selection. Native Store and Talk pass that return and the original
15-second draft assertions on both Android versions. The Android 17 Social
partition also exposes lost private and group selection on offline Activity
recreation. The saved route now retains the selected group as well. The fresh
identity runs are
[Android 10](https://github.com/robelene112/redsquare-android/actions/runs/45719464948)
and [Android 17](https://github.com/robelene112/redsquare-android/actions/runs/45719464745).

The first cursor-corrected scale run independently returns the new signed
off-screen reply and preserves the reading body at [136,695][788,829] in every
observed frame. It later stops at the reaction observer because the tap
landed on the earlier-history button over a clipped reaction. The original
Android hierarchy replays to a full 48dp reaction below that same reading
body. The raw trace still contains a 788ms cold frame and that run remains
failed. The [new frozen workload](https://github.com/robelene112/redsquare-android/actions/runs/45719465413)
uses the corrected target, with the original frame and tap budgets.

A focused Android 17 Spaces journey also hit its existing 20-second incoming
history deadline. In the retained trace, selected-channel refresh took
18.4 seconds, with individual peer responses under 100ms. The receiver now
reuses the already verified original when applying unchanged historical
authorization checks. All 491 local core and service checks pass. The public
cache also verifies the same committed bytes in buffered chunks after a
separate Android 17 large-photo run stopped before the eighth visible row.
The two changes pass their focused journeys on both Android versions,
including the original Android 17 deadlines for
[large photos](https://github.com/robelene112/redsquare-android/actions/runs/45717763616)
and [Spaces recovery](https://github.com/robelene112/redsquare-android/actions/runs/45717763340).
The new Chat route also passes both offline identity runs.

The controlled full-Social trace again reproduces the extra large-photo
request. The same feed owner, wallet object, policy, refresh counter and
network state record a cancelled read followed by another limit-20 request
53ms later. The product now observes normalized archive inputs inside one
foreground job. Actual input changes still cancel stale work. Identical
composition passes keep the current request. The
[Social diagnostic](https://github.com/robelene112/redsquare-android/actions/runs/45721491880)
repeats the original runtime sequence and original byte and row assertions.
The signed local 0.1.144 build predates this last correction. Candidate 143
remains an immutable historical test checkpoint and the live release is 142.

## Accepted #146, continue #147

Spaces search, grouped Activity and exact links pass on Android 10 and
compact Android 17 against product source `08480e245`. Both runs use a
real Android notification and a second application process to open the
same independently observed signed reply. The authorized local search
history includes messages, articles and files. Scope checks exclude revoked
channels and stale account or node routes. The compact exact reply keeps its
reading position. Its visible body area at 200% text still needs the final
#147 layout pass.

The [#146 acceptance record](evidence/ticket146/final-acceptance.json)
includes both terminal journeys, the 490 passing JVM tests per run, exact
APK and evidence hashes, the retained diagnostic runs, and the separate
live push, node, provider and physical-device qualifications. Continue with
the integrated source, native fidelity, performance, upgrade and beta gates
in #147. The ordinary beta has had no promotion from #146.

## Accepted #145, continue #146

Android 10 and compact Android 17 complete private message reporting and
review, the signed admin log, and channel or Space writing pauses. A running
report review closes when the administrator's access is revoked. Owned browser
peers measure the microphone becoming silent under a timed pause and resuming
only after explicit unmute. The [#145 evidence record](evidence/ticket145/final-acceptance.json)
retains the provider, room, migration and Android results. Report reasons are
held by the Spaces authority. Encrypted content still needs the device keys.
Continue #146 and then the integrated beta acceptance in #147.

## Accepted #144, continue #145

Reusable Spaces voice and video rooms start with both capture devices off.
Android 10 and compact Android 17 verify the same exact source against real
three-party audio and video, permission denial and revocation, keyboard and
landscape layout, cross-module audio, staff moderation and wallet/node changes.
The [#144 evidence record](evidence/ticket144/final-acceptance.json) includes
the six passing ordinary Talk and File Share runs and the earlier diagnostic
captures. Capacity is three participants in the measured environment. Continue
#145 through #147 sequentially. Integrated beta delivery is in #147.

## Accepted #143, continue #144

Spaces file channels use an independent storage provider selected by the
owner. The [#143 evidence record](evidence/ticket143/final-acceptance.json)
ties Android 10 and compact Android 17 to the exact source, real file picker,
signed terms, capacity, expiry, byte-exact recovery across separate process
restarts, and distinct local and shared removals. The supported activation
path is a zero-cost offer. Live provider and node availability remain
operational gates. Continue #144 through #147 sequentially. Public beta
delivery stays in #147.

## Accepted #142, continue #143

Article channels support real public Stack references, private encrypted
publications, editable Markdown, scoped drafts and native publication
review. The [#142 evidence record](evidence/ticket142/final-acceptance.json)
ties the actual Android 10 and compact Android 17 journeys to the signed
original, the independent recipient and the recovered Android processes.
Continue #143 through #147 sequentially. Integrated release verification and
public beta delivery are in #147.

## Accepted #141, continue #142

Protected direct and group Chat, explicit legacy transition, wallet and
history backup, read-only archive access, and fresh device replacement are
accepted. The [#141 evidence record](evidence/ticket141/final-acceptance.json)
ties Android 10 and 17 force-stop and physical-send results to the exact
source and connects the isolated service, legacy Chat and wallet proofs.
Continue #142 through #147 sequentially. Integrated release verification and
public beta delivery are in #147.

## Accepted #140, continue #141

Native Spaces conversations and threads, edits and moderation placeholders,
reactions and staff pins, separate recoverable drafts, unread indicators and
notification preferences are accepted. The
[#140 acceptance record](evidence/ticket140/final-acceptance.json) ties exact
Android 10 and 17 artifacts and distinct-process evidence to their source.
Continue #141 through #147 sequentially. Legacy Chat E2E starts in #141.
Public beta delivery and integrated scale and device checks remain in #147.

## Accepted139, continue140

Community channel/category administration, roles, private access, explicit
ownership transfer, archive/reopen and owner-confirmed dissolution are accepted.
Measured source `b0b659d1ca25e34944d9253c5506c792d75c27c4` passes the current251core/156service
catalogue and whole untraced native44854528463 with both actual visual reviews.
All1174frames/21capture pairs,47controls,2IME records,4PIDs/two kills/two terminal
cases and independent encrypted create/edit/history effects are checked againstB.
Historical Android10 public-management and Android17 private/ownership evidence
retain their exact source scopes and explicit bounded-memo semantic bridge.
See [final139 acceptance](evidence/ticket139/final-acceptance.json) for all five criteria,
source/artifact identities, the qualified summary-count typo and retained failures.

Continue140-147 sequentially, one implementation issue at a time, without stopping
at a source/CI checkpoint. Message threads/reactions, legacy Chat E2E and other
content/provider/release features remain subsequent scope. Beta142 and production
node/provider/public-write/file-hosting gates stay unchanged. Keep1/36/55/84/86/105
open; Vault rental restoration is source-only UNDEPLOYED. Older entries below are
historical and do not override this current boundary.

## Accepted138, continue139

Community discovery, creation and reviewed admission138 are accepted at product
source `51dac3c6d1fd21092c26a55b3921caf144adb15c`, with the observer-only
Python3.10 correction at `91011c8611437f428592eb849332a9b66cd24f2f`.
Complete Android10 run44617057656 and Android17 run44612699802 each pass244 core,
70 service and four Rust cases plus two actual process kills and two native
terminal journeys. Independent actual-archive reviews inspect all2040 original
movie frames against approved B, with zero remaining findings. The exact source
bridge retains Android17's original provenance; failed parents remain failed.
See [the final138 receipt](evidence/ticket138/final-acceptance.json) for exact hashes,
scopes, recovery evidence and limits.

Real My Spaces, public discovery/reading without membership, explicit rules/Join,
private invitations/expiry/revocation, editable public/private starters, images,
member names/Profile/Chat and per-channel draft/pixel recovery are verified.
Loaded avatars survive remount; known public links restore authenticated cached
reading before background network work. The public barrier is armed but not yet
entered at that observation, not a fresh membership/network confirmation.
The320dp/font200 checks and three independent configuration probes pass.
Pinned schema4 framework rehearsals retain their owned-adapter qualification.

Continue139–147 sequentially, one implementation issue at a time, without a
checkpoint stop. Channel administration/roles/private access are139; complete
integrated regression and release are147. Ordinary beta142 stays unchanged.
Production node/provider activation, public development or financial writes,
automatic community file hosting, physical/OEM and Play acceptance remain separate.
Legacy Chat is not yet claimed end-to-end encrypted. Keep1/36/55/84/86/105 open;
Vault rental restoration remains source-only UNDEPLOYED. Older entries below
are chronological history and do not override this current boundary.

## Accepted137, continue138

The first private-community slice137 is accepted at product/workflow
`7bebfc7166ea156609c7252919489c06dcc4cde6`. Complete Android10/17 parents
44479447119/44479449567 each pass244 core,22 service and four Rust cases plus
actual distinct-PID recovery. Both actual-archive review axes accept the native
flows and all1129 original movie frames. The approvedB header, explicit invite/
join, independent encrypted effects, pixel/draft preservation and exact-original
recovery are verified. The final Join-exit flash correction is included. A test-only
follow-up also verifies foreign/misrouted/stale callbacks and partial reordered
page rollback; its complete JVM check passes244 core and26 service cases.

The library/JNI/Keystore10/17/16KiB foundation and pinned0.3.2/0.3.15 framework
rehearsals retain their narrower recorded scopes. Full integrated regression and
the remaining Spaces features are not claimed by this slice. Continue138–147
sequentially without a checkpoint stop. Public beta142 stays unchanged; actual
node/provider activation, public development/financial writes and automatic
community file hosting remain separately gated. See [the packet](evidence/ticket137/README.md) for exact originals,
rejected observations, provenance corrections and review limits.

## Earlier137 source-stage client and native routes

The durable application coordinator now creates a private community, preserves
signed originals across lost responses, verifies invitation previews without
joining, explicitly requests admission, admits through the existing owner and
shares actual historical keys. Two independent client identities exchange real
ciphertext through the SQLite service. Source includes native navigationB,
account/node-scoped encrypted local rows, channel drafts and invitation routes.
The Android main code compiles, but rendered/OS/process journeys and the actual
Saito node adapter rehearsal are still pending. Do not close137 or publish this
as an accepted Spaces release. Beta142 remains the ordinary public release.

The narrower fixed-fbe recovery/JNI checkpoint has three complete accepted
Android10/17/17-16KiB parents and both independent actual-archive reviews; see
`docs/evidence/ticket137/runtime-recovery-v3/`. It proves no functional UI or
Android process boundary. Continue137, then138–147 sequentially. Production
node/provider activation and automatic community file hosting remain separate.

## Delivered prerequisites133/135, functional Spaces next

Signed [beta0.1.142](https://davidengelen.nl/redsquare/) retains loaded quoted
originals during scrolling and immediately displays Like counts from zero or
missing totals, with stale counts prevented from undoing the local result.
Complete Android10/17 parents44394701943/44394697009 pass at source90b5aadb;
independent actual evidence reviews inspect all570 full-run movie frames and
forty numeric checkpoints. The inherited catalogue/collector/callback and API29
assumption qualifications remain explicit. Actual signed139-to142 updates pass
on both SDKs with reviewed observer-only source bridges. Exact public bytes,
package, certificate, version, page, metadata and notes are verified. Final
independent public review is recorded in the [delivery packet](evidence/ticket135/README.md).

Continue directly with137, then138–147, one implementation ticket at a time,
under134 and approved native navigationB. No functional Spaces code exists at
this checkpoint. Do not stop after this prerequisite delivery. Older handoff
claims that133/135 are pending and stop-after132 notes are historical. Keep
1/36/55/84/86/105 open; physical/OEM/provider/Play and actual node activation
remain separate. Vault rental restoration remains source-only UNDEPLOYED.

## Current implementation sequence: Spaces

The owner now authorizes functional Spaces (2026-11-18), including the necessary
sequential implementation slices under specification134. Earlier planning-only
and stop-after132 boundaries are superseded for this sequence. Finish133, then135,
then Spaces, one issue at a time. Follow the prospective quality plan and native
prototype B; run affected checks per slice and complete integrated verification
at shared/final milestones. Preserve original failures and all existing gates.
No production node/provider activation or public test/financial write is implied.

This project uses Matt Pocock's upstream workflow:

`grill-with-docs -> to-spec -> to-tickets -> implement -> code-review -> retro`

The owner requests each planning phase. Once a ticket's implementation is
requested, carry its code, verification, review, fixes and commit to completion.
Work through tickets sequentially; a request to implement a sequence authorizes
that sequence. Use a fresh session per ticket when practical. Ralph is not used.

## Delivered composer recovery #132, next #133

The requested single-ticket implementation is complete in
[ordinary signed beta141](https://davidengelen.nl/redsquare/). Sourceb929 keeps
original signed attempts independently recoverable while new writing stays
usable, and isolates cancelled-read callbacks from current reads. Complete10/17
parents, actual signed139-to141 updates, independent Spec/Standards reviews and
whole public APK/page/metadata/notes/version/certificate checks are accepted.
Use [the final packet](evidence/ticket132/candidate141/README.md) for exact source
bridges, inherited qualifications, original failed runs and final receipt. The
frozen original collectors remain failed; no application assertion or native
deadline was relaxed, and no passing prefix supplies acceptance.

Stop after this ticket until the next owner implementation request. #133 is next,
then #135, one issue at a time. These remain prerequisites for functional Spaces;
its approved navigation B and isolated prototype are unchanged. No functional
Spaces tickets are created by this delivery. Keep #1/#36/#55/#84/#86/#105 and
physical/OEM/live-provider/Play gates open; source-only Vault rental stays
UNDEPLOYED. Ordinary QA remains agent-owned, with no public test post or live
node/provider/financial write. The earlier beta139 completion below is history.

## Earlier delivered lifecycle and recovery follow-up

The owner-approved [specification #117](https://github.com/robelene112/redsquare-android/issues/117)
and sequential children #118–#131 are delivered in
[signed beta 0.1.139](https://davidengelen.nl/redsquare/). The twelve review defects
and manual received-file storage controls are complete. Both complete Android
10/17 runs, actual signed 131-to-139 updates and independent source, evidence and
public delivery reviews pass with explicit catalog, API 29 and inherited
qualifications. The actual downloaded APK, page, metadata, notes, version and
signature match. See [the #131 packet](evidence/ticket131/README.md).

Signed product and Android 17 use source `9513495d`. Android 10 uses `e72ec7de`,
which changes only the reviewed host observer; app and native test code are
identical. Original frozen collectors remain failed. The separate catalog
assessment preserves all native goals and remaining validators, without
assembling passing prefixes or fabricating archives. Original unsuccessful
observations remain preserved.

The approved sequence is complete. Await the owner's next implementation request.
Keep #1/#36/#55/#84/#86/#105 open: physical/OEM, live node/provider/schema/funding
and Play gates remain. Source-only Vault rental restoration stays UNDEPLOYED.
Ordinary QA stays agent-owned. No node/provider activation or public financial
write occurred. Older stop boundaries below are historical and were superseded
only for this completed approved follow-up.

## Earlier completed feed refresh scope

Feed refresh spacing [#116](https://github.com/robelene112/redsquare-android/issues/116)
is delivered in [signed beta 0.1.131](https://davidengelen.nl/redsquare/).
The strip attaches directly below the tabs while preserving the reading viewport,
pointer pass-through and truthful refresh timing. Complete Android 10/17 runs,
actual signed 127-to-131 updates and independent source/evidence reviews pass
with the explicit inherited classification and Android10 fixture qualifications.
Actual public page, metadata and downloaded APK bytes/version/signature pass.
See [the #116 packet](evidence/ticket116/README.md) for final independent delivery acceptance, exact source bridges, retained failed
runs and limits.

Stop after #116 until the next owner request. Keep #105 and #1/#36/#55/#84/#86
open. Physical/OEM, actual provider/node/schema/funding and Play gates remain;
Vault rental restoration remains UNDEPLOYED. No additional module, node/provider
operation or public financial write is authorized. Ordinary QA is agent-owned.

### Earlier beta 130 delivery

The approved Vault/Store specification105 and native slices106–115 are delivered
in [signed beta 0.1.130](https://davidengelen.nl/redsquare/), including the owner's
Saito Talk call-screen polish. Both complete SDK primaries, actual signed updates,
independent reviews and public APK/page/manifest verification are accepted with
the explicit reporting erratum described in [the115 packet](evidence/ticket115/README.md).
The original frozen collectors did not pass; intentional process-death starts are
classified separately from terminal completions without changing native goals.
Exact per-source snapshots and original failures remain preserved.

Stop after this combined delivery until the owner's next request. Keep105 and
1/36/55/84/86 open. Real node/provider/deployed-schema/funding, physical/OEM and
Play prerequisites remain under36 and OWNER_INPUTS. Source-only Vault rental
restoration stays UNDEPLOYED. No new node/provider operation or public financial
write is authorized. Owner phone review is for the delivered beta; ordinary
software QA remains agent-owned. The earlier stop-after104 boundary below is
historical and was superseded only for this completed trajectory.

Native Saito Talk [104](https://github.com/robelene112/redsquare-android/issues/104)
is delivered in signed beta 127: direct Chat audio/video and group rooms/links.
Complete Android 10/17 checks, signed updates, independent reviews and actual
public delivery checks pass. See [the packet](evidence/ticket104/README.md).
Historical Talk boundary: stop after #104 until the next owner request; keep
#1/#36/#55/#84/#86 open. Real device/live-service/default HTTPS
qualifications remain unchecked as TALK_LIVE under #36. No node/provider/Play
operation or public Saito development write is authorized. Ordinary phone QA
remains delegated to the agent.

Native Fileshare [issue103](https://github.com/robelene112/redsquare-android/issues/103)
is delivered in signed beta116. The owner's request covered native private-Chat
files, accepted/started background and screen-off continuation, Android progress
and Cancel, complete verification/reviews and beta delivery. Both complete SDKs,
exact signed updates and the independently reviewed fixture-only source bridge
are recorded in [the packet](evidence/ticket103/README.md). Preserve original
failed runs and inherited evidence qualifications.

Historical103 boundary: stop after103 until the next owner request. Keep #1/#36/#55/#84/#86 open. Real device/OEM, live selected-node
Relay/Stun/traversal and fully initialized community-peer qualifications remain
under#36 alongside provider/Play prerequisites. Do not ask the owner to repeat
ordinary emulator/development tests. No node/provider/Play operation, public
Saito write or additional module ticket is authorized by this completed slice.

The preceding issue102 is delivered in signed beta112. Preserve its accepted
full-run catalog erratum and fixture-only source bridge. Work stays sequential;
start a new implementation only when the owner asks for another ticket.

The rental scopes retain `StoreRentalCreationPreviewTest` and
`StoreRentalAccessPreviewTest` under their individual bounds of 180 seconds.
`StoreRentalPaymentPreviewTest` adds all seven advertised methods and the
USDT-denominated rental under a separate bound of 180 seconds, additively in complete
Purchase/full Wallet. Tests use the historical signed-transaction clock only for
local new-purchase availability under DEBUG/dev/emulator guards. Provider access
and restoration still use separately executed WASM NOW/actor decisions. Original
financial, read/navigation and modal deadlines remain. Focused observations never
replace #115's frozen complete-source SDK, signed-update or public delivery proof.

## Load the real skills

Read `.agents/skills/<name>/SKILL.md` before a phase and follow its referenced
files. Use the agent's Skill tool if available; otherwise read the files directly.
When a skill delegates to another skill, load that dependency too. Merely saying
"I am using grill-with-docs" does not load its interview and writing instructions.

The source revision and hashes are recorded in `.agents/skills.lock.json`.
Upstream skill files are unchanged. Project-specific choices live here and in
the tracker configuration, rather than in edits to upstream skills. Session
instructions from the owner take precedence.

## Phase selection

| User asks for | Read and use | Outcome |
| --- | --- | --- |
| Help choosing a workflow | `ask-matt` | Recommend the appropriate phase. |
| Grill a feature or initial scope | `grill-with-docs`, `grilling`, `domain-modeling` | Resolve decisions; record terminology and qualifying ADRs. |
| Turn the agreed discussion into a spec | `to-spec` | Publish a GitHub specification with behavior, boundaries and testing decisions. |
| Split the spec into tickets | `to-tickets` | Agree and publish demonstrable vertical slices with blocking relationships. |
| Implement a ready ticket | `implement`, `tdd` | Build and verify the agreed behavior; review, fix findings and commit. |
| Review a change | `code-review` | Separate standards and specification findings against an explicit base commit. |
| Improve the development process | `retro`, `writing-for-agents` | Propose environment, navigation and automated-check improvements. |
| Investigate a technical fact | `research` | Findings from primary sources. |
| Resolve uncertainty through a prototype | `prototype` | A bounded experiment, not silently shipped application code. |
| Resume a long session elsewhere | `handoff` | Durable context pointers and remaining work. |

User-invoked orchestration skills have `disable-model-invocation: true`. A user
can request them in plain language; a literal slash command is not required.
Reusable skills such as `tdd` and `domain-modeling` support the relevant phase.

## Grilling and specifications

During grilling, ask exactly one question at a time, provide a recommended
answer, and wait for the owner's response before asking the next question.
This explicit owner preference overrides upstream grilling's batched rounds;
keep the design tree internally and select the next ready question from it.
Research repository facts instead of asking the owner to supply information
the agent can inspect.

Existing Red Square capabilities are the release baseline within the agreed
application scope. Research their actual behavior and implement compatible
native equivalents. Source inspection and interoperability checks belong to the
agent. Do not turn unfinished research into a request to drop an existing feature.
Surface a demonstrated incompatibility or blocker with evidence and options.
This policy does not automatically add other Saito modules or reverse explicit
scope decisions such as deferred iOS and complete history migration.

`grill-with-docs` loads `grilling` and `domain-modeling`. It creates the glossary
and ADRs lazily. These files do not record every answer, so retain the same
conversation when the owner requests `to-spec`. Read the proposed spec against
the actual answers before publishing. Keep unresolved choices visibly open.

`to-spec` synthesizes the settled conversation; it does not repeat the grill.
Its testing boundaries must be understandable and agreed before unattended
implementation. `to-tickets` proposes granularity and dependencies for the owner
to review before publication. Specs describe the destination; tickets describe
small end-to-end behaviors that get us there.

## Where Wayfinder fits

Wayfinder is optional planning before `to-spec`, not an implementation phase:

`wayfinder -> resolved decisions -> to-spec -> to-tickets -> implement`

Use it when the route to the goal is unclear and resolving it requires several
planning sessions. It keeps a map of decision tickets so the next session can
pick up an unresolved question without reconstructing the whole conversation.

For example, if the app cannot yet be specified because native Saito signing,
wallet compatibility and mobile data access need separate investigations,
Wayfinder can organize those decisions and experiments. For a feature such as
"export my wallet" that we can settle in one conversation, use `grill-with-docs`.

Wayfinder's tickets ask questions. Implementation tickets deliver working
behavior. Resolving a Wayfinder map therefore does not replace writing a spec
and implementation tickets. Suggest Wayfinder when this condition arises;
the owner chooses whether to start it. It is not required for every app-wide grill.

## Native evidence collection and identity accounting

Retain the original class/action deadlines and require the native result, not adb
exit status alone. Android can abort instrumentation with exit0 and no `OK` marker.
Bound every post-class archive or diagnostic read so a dead package manager cannot
consume the whole job budget. Capture failure buffers before a potentially blocked
archive; retain the actual failed output and never retry a native assertion silently.

Keep terminal 0/-4 observations, deliberate status 1 process-death starts and separate
provisioning probes distinct. A killed test cannot fabricate normal completion.
A reporting correction must preserve the original frozen inputs/failure, bind its
own reviewed code and erratum, retain every native goal and later validator, and
emit an explicitly qualified result from its first report. Use the exact input
snapshot for each accepted SDK. Never substitute a newer harness/contract into an
older source-bound assessment or assemble successful prefixes from failed parents.

On the VPS, check the actual mount and free space before a large build or proof
download. Reuse the pinned build cache and keep one verified compressed original
per proof that needs local retention. Read only the needed members or use one
temporary extraction, then remove it once the original and result are verified.
Keep short receipts with the run and artifact IDs, source revision, and archive
checksum. Check free space again at the end of the work and clear superseded
generated builds and duplicate downloads before starting another round.
Check available RAM before local builds or trace analysis. Keep large APKs and
test archives on the additional disk because `/tmp` and `/dev/shm` on this VPS
use RAM. Worktrees using the updated `scripts/android-build` share one bounded
Gradle container at a time per user. Older wrappers coordinate only when they
share the same cache. Stream checksums and archive members, use hosted emulator
jobs, and remove temporary trace extracts as soon as analysis finishes.

## Sequential implementation and review

### Development completion and parked release work

On2026-10-19 the owner explicitly requested finishing the remaining development
tickets with placeholders and parking owner setup, including unfinished KVK,
credentials, actual service activation and phone checks. Use the existing app
name until the later branding choice. Keep these actions in OWNER_INPUTS.md.

Native feature tickets track implemented behavior, verification at the agreed
owned seams, review and signed beta delivery. When those are complete, transfer
their exact outstanding real-provider, deployment or physical acceptance items
to the open release checklist in36, link both tickets and record the owner's
parking decision before closing the development ticket. Preserve the actual
requirements and evidence limits. A transferred check stays visibly pending;
placeholder values and controlled fixtures never satisfy it.

Issue36 and parent specification1 stay open until their real release criteria
are met. This staging keeps independent app work moving while preserving the
complete first-release scope and the established production boundaries.

### Observing hosted proof runs

Check the background monitor's liveness and the age of saved status files.
Confirm progress with fresh primary workflow metadata before reporting a long
wait. If the monitor exits or its snapshot stops updating, use a fresh
`gh run view <id> --repo robelene112/redsquare-android --json status,conclusion,jobs`
or the primary API, and resume complete artifact collection. Record a local
monitor failure separately from the actual GitHub Actions conclusion. Preserve
original logs and every application assertion and deadline.

### Implementation steps

1. Read the named ticket, its originating spec, current code and applicable
   standards. Confirm every blocker is complete. State the behavior to deliver.
2. Record the starting commit as the review base. Use the current working branch
   unless the owner requests another; preserve unrelated changes.
3. Implement the ticket at its agreed testing boundaries using `tdd`.
   `store-crypto-viewport` and its Android17 variant isolate the original
   StoreCryptoViewportPreviewTest under its unchanged480second bound:24actual
   review/invoice cells, native IME input and48dp actions. The helper establishes
   native focus/IME readiness before replacement and verifies quantity before and
   after dismissal. Complete purchase and full Wallet retain the class additively;
   focused passes never replace complete SDK acceptance or prove an old failure's
   cause. Preserve the source-qualified original failures and financial deadlines.
   `vault-custom-access` and Android17 add VaultCustomAccessPreviewTest under its own180second class bound at the actual native access editor/owned signed peer/document boundaries. Independently executed WASM decisions distinguish wrong/correct inputs; exact signed file bytes and original account/node state remain required. Full Wallet retains it additively.
   `vault-completed-cleanup` and Android17 add VaultCompletedCleanupPreviewTest under its own180second class bound at the native UI/actual encrypted filesystem/fresh runtime seam. A completed upload must recover despite an incomplete original source descriptor and finish cleanup without resending. This runtime reset does not replace the separate distinct-PID process proof. Complete upload and full Wallet retain it additively.
   `vault-funding-race` and Android17 add VaultFundingRacePreviewTest at the existing native system-PIN/owned-node and public wallet-reservation seams, under its own180second class bound. Another payment takes the reviewed input during Vault authentication; the unsent Vault operation must remain discardable without altering the other payment. Full upload and Wallet retain it additively.
   `vault-upload-viewport` and Android17 add VaultUploadViewportPreviewTest under its own180second class bound. The existing reversible native viewport seam checks12 real320/412dp,100/130/200percent font, light/dark cells for the retained file, deposit, fee and48dp reachable actions before any publication. Full Wallet retains it additively.
   `vault-upload-process` and Android17 add the host-driven VaultUploadProcessRecoveryTest at the existing real process/Keystore/native UI/owned peer seams, with the shared120s per-phase bound. The first process performs a real reviewed/PIN-authorized mint before deliberate termination; the cold process requires new system authentication and sends the original file without another mint. Wallet/node, unsent Chat and retained Fileshare state and original installation restore are checked. Complete upload and full Wallet retain it additively.
   `vault-upload-background` and Android17 add VaultUploadBackgroundPreviewTest at the real Android notification/power state and owned node IO seam. Its180second class observes module/Home navigation, a noninteractive display and fresh post-upload ownership IO within10s before waking; native completed return has15s. Full Wallet retains it additively.
   `vault-upload-cancel` and Android17 add VaultUploadCancellationPreviewTest at the actual Android foreground-notification/native signed-peer seam, under its own180second class bound. It cancels a received upload before its held reply and requires a read-only authenticated remote-file recovery within15s, with no extra mint or upload. Full Wallet retains it additively.
   `vault-provider` and Android17 add VaultProviderPreviewTest at the real controlled Android provider/Intent/native UI seam. Its180second class covers delayed Share preparation, module changes, cancellation, joined provider-worker cleanup and actual permission revocation on an otherwise grant-only fixture path. Full Wallet retains it additively.
   `vault-upload-large` and Android17 add VaultUploadLargePreviewTest at the existing native document/peer/PIN seam, under its own180second class bound. The full4MiB upload has a new60s completion goal; small-file25s and all inherited goals remain. Full Wallet retains it additively.
   `vault-upload-recovery` and Android17 add VaultUploadRecoveryPreviewTest at the owned native peer/document/system-PIN seam. Its180second class covers delayed node ownership without retransmission and authenticated rejection recovery with the exact original mint/file. Full Wallet retains it additively.
   `vault-share` and its Android17 variant add VaultSharePreviewTest at the existing native Intent/document-provider seam, under its own180second class bound and additively in full Wallet. Sharing never grants publication or replaces the original launch endpoints.
   `composer-quote` and its Android17 variant isolate the existing quote
   publishing journey under its unchanged180second class bound. Full and
   complete publishing scopes retain it. Failure/pass observations record
   wall/test clock progress and real signature lookup/persistence outcomes;
   they never replace the original twenty-second availability goal.
   `agreement-post-queue` and its Android17 variant isolate the existing two
   Post policy/queue methods under their unchanged180second class bound.
   Complete agreement/full scopes retain both, including original signatures,
   publication permission, cancellation and node-availability goals. Run focused
   checks during development and the relevant full suite at completion.
   Viewer69 adds ImageViewerPreviewTest and ImageViewerViewportTest to the
   `image-viewer`/Android17 focused scopes and full Social, each with its own180s
   class bound. The existing native UI/controlled signed-media seam exercises
   physical keyboard focus, zoom/navigation/reset, themes/large text/landscape
   and focus return. ImageViewerMotionTest adds real pinch/menu movement and
   actual display recordings under normal/zero motion, also180s in full Social.
   TalkBackImageViewerPreviewTest extends pinned actual speech
   observation in Chat with its own180s bound; `status-talkback-viewer` and its
   Android17 variant isolate only that new class during iteration, with the same
   pinned service setup and restoration. Full Chat retains every original class.
   New long image descriptions allow
   15s completed speech, while prior callers retain their original bounds.
   Search65 adds SearchEntryPreviewTest to the existing `search` and Android17
   scopes, with its own180second class bound after the unchanged original Search
   class. Complete Social retains both. The existing native UI/controlled-peer
   seam exercises real keyboard visibility, explicit IME submission and clearing
   without new history reads. SearchPresentationPreviewTest and
   SearchReadingPreviewTest add independent sections/exact identity and retained
   visible position through thread/profile/recreation at that same seam.
   SearchRecoveryPreviewTest verifies explicit continuation, synchronous disposal
   before IO cleanup and username-only retry. SearchViewportPreviewTest checks
   invalid-input feedback, real IME and 48dp actions across light/dark 100/130/200%
   text sizes using the existing reversible viewport fixture.
   Each class has its own180second bound and remains in full Social. Existing protocol,
   cache, identity and deadline goals are unchanged. These checks do not establish
   physical-phone performance.
   `avatars` / `avatars-android17` exercise82 at the existing native UI,
   controlled signed-peer and local HTTP boundaries. Each of the propagation,
   identity journey, cache, recovery and actual-motion classes retains its own
   180second bound and additive inclusion in complete Social. Preserve signer,
   node, signed-removal, bounded-cache, lookup-coalescing and restoration goals.
   Native movies require the resulting picture/removal in retained display
   frames under actual system scale0/1; a functional pass alone is not motion
   acceptance. Focused proofs do not replace94's final full-source verification.
   `like-pulse` / `like-pulse-android17` exercise actual native input and original
   motion1/0 frames across feed/thread/profile, plus the original repeated-input,
   identity/isolation and pending-Repost classes. Every class retains180seconds.
   Full Social includes the new motion class additively. Platform label nodes may
   sit under same-bounds clickable parents; verify the actual labelled action.
   Count digit growth may widen a target, but row top/height and48dp access remain.
   Inspect tap-timed native size changes at normal motion and static feedback at0;
   endpoint or final-frame assertions alone do not prove animation quality.
   `thread-redesign` / its Android17 variant retain all 16 affected methods,
   including original Browse, typography, feed reading and private/group Back.
   The new recovery, narrow/pixel viewport and motion classes each retain their
   180-second bound and additive full Social inclusion. Matrices cover 12 cells
   per OS at 320/412dp, both themes and 100/130/200% text, real IME, exact unsent
   drafts, reading anchors, outage and Retry. Measure native 48dp click targets,
   separately from their inner 40dp paint. Use the existing localized Details
   label and preserve original Browse deadlines while revealing lazy rows.
   Record history and refresh in separate bounded native phase movies at real
   motion scales 1/0. `thread-narrow` / its Android17 variant isolate the same
   six-cell narrow class with unchanged assertions and 180-second bound. Extra
   no-input display observations retain the original capture and actual geometry;
   successful later frames alone establish no earlier defect or its cause.
   `feed-redesign` / its Android17 variant exercise88's actual signed link
   targets, node hints and raster previews; delayed physical refresh and outage
   recovery; exact feed anchors; and real post/reply/quote drafts and IME at
   320/412dp in both themes and100/130/200% system text. A separate native
   no-test-clock media class retains original frames under actual motion0/1.
   Each new class has its own180second bound and additive full Social inclusion.
   Focused runs also retain the original affected post/content/composer/Following
   classes; full Social keeps those once in their original groups. Every class
   outcome remains required. External link intents are intercepted at Android's
   existing boundary and do not open public providers during these checks.
   `feed-writing` / `feed-writing-android17` isolate the affected six writing
   classes (eight methods), each retaining its180second bound. The native matrix
   keeps the real IME, exact recovered text, visible text ink and the complete
   editor geometry at320/412dp and100/130/200% in both themes. Wait for actual
   destination navigation after Save draft, not field absence during saving.
   Acknowledge native Gboard education only through its package-scoped real
   control; never reduce font scale or hide the keyboard to satisfy geometry.
   `profile-redesign` and `profile-redesign-android17` exercise the real signed
   identity/history boundary, own/public viewport matrices, local draft editing
   and exact post/pixel return from a conversation and author editing. Each of
   the four classes retains its own180second bound and full Social inclusion.
   The matrices use320/412dp, both themes and100/130/200% system text; platform
   state and original wallet identity are restored after the Activity closes.
   Native proofs normally use the standard Ubuntu24.04 runner. An optional
   `runner_os=ubuntu-22.04` selects the other standard x64 pool with the same
   Android images and test bounds. An optional exact `source_ref` permits a
   before-change baseline; retained proof-source/workflow/runner files distinguish
   the checked-out source from the workflow revision. Never report the workflow
   SHA as the tested app source when those differ.
   `first-use` / its Android17 variant require the12-cell native first-use
   density matrix and a separate180s actual normal/zero interrupted-dismissal
   class. `first-use-motion` isolates only that new class during iteration.
   Complete Chat retains both classes. Add new scope choices to both runtime
   exclusion guards in android-proof.yml as well as its choices list.
   Original frame/reading/IME/motion goals
   and bounds remain; focused passes do not replace94's final app-wide proof.
   `profile-editor` / its Android17 variant cover an unsent profile preview,
   actual keyboard and physical local Save draft/recovery, one180second class
   at the existing native/controlled-peer seam and additive complete Social.
   `profile-hierarchy` / its Android17 variant cover native profile identity,
   selected history and secondary confirmations at the existing controlled-peer
   seam, one180second class and additive complete Social inclusion.
   `group-invitation-recovery` / its Android17 variant cover imported-ID recovery,
   explicit clipboard paste, invalid/mismatched links, trust/current-node preview,
   cancellation and deliberate signed Join at the existing native/controlled-peer
   boundaries, one180second class and complete Chat inclusion.
   `group-invitation-share` / its Android17 variant cover the real device clipboard
   and intercepted Android share chooser with the original compatible invitation,
   one180second class and full Chat inclusion. No external delivery is claimed.
   `group-setup` / `group-setup-android17` cover individually selected/validated
   group members at the existing native UI and controlled-peer boundaries, with
   their180second class bound and complete Chat inclusion.
   `chat-entry` and `chat-entry-android17` run the native local-contact/key-entry
   journey with its180second class bound. Complete Chat scopes also retain it.
   `publisher-routes` and `publisher-routes-android17` isolate the native publisher
   route classes and existing offline policy reader, each with its own180second
   class bound. Full scopes retain both. Controlled Android intent interception
   prevents real email or external request delivery; it is not operational proof.
   `agreement-group` and `agreement-group-android17` isolate the existing seven
   group publishing methods with their unchanged180second bound. Failure-only
   raw peer counts and all-root Compose captures distinguish missing submission
   from offscreen feedback. Complete agreement/full scopes retain every original
   group method and assertion. Focused proof is not complete acceptance.
   `agreement-surfaces` and `agreement-surfaces-android17` isolate the existing
   four publishing-surface methods with the same180second bound. Their Compose
   trees and native captures distinguish offscreen Chat actions from wrong state;
   complete agreement/full scopes keep all surface/recovery gates.
   `agreement-recovery` and `agreement-recovery-android17` isolate native policy
   recovery during development after the preceding21 agreement cases passed.
   The separate180second recovery class bound and its assertions remain;
   complete `agreement` and full scopes retain every preceding agreement class
   and this recovery gate. The separate publishing-process protocol proves an
   actual process death and distinct recovery PID, with each shared host phase
   retaining120seconds and independent restoration. Existing process gates keep
   their identities and deadlines. A focused success is not complete acceptance.
   API29 photo-history cases independently require actual JVM heap parity with
   Android's declared memory class before fixture writes. The image can start a
   16MiB process despite declaring512MiB; keep any failed native goal failed and
   retain its metadata. The ordinary emulator lifecycle is preserved: a later run with
   service restarts failed headless-worker verification. That fixture change was
   removed; the exact failure cause remains unproved. Do not treat focused successes as full acceptance or combine
   partitions from different complete dispatches.
   Ticket115 additionally checks the actual target-process heap before any
   application acceptance class. A positively measured API29 mismatch can reject
   that entire disposable emulator boot, with at most3whole cold boots using
   byte-identical image/AVD/RAM/heap configuration. No heap properties or individual
   services are modified/restarted. Retain every raw boot/probe/config/shutdown
   record; other probe/boot errors fail. The separate one-case JUnit provisioning
   observation is retained in.log, verified and reported separately from original
   application identities/completions. Native heap guards, all application
   payloads and class/request deadlines remain. This is a pre-test provisioning
   gate, never a retry of an application assertion. See115's prospective contract.
   Original diagnostic packets remain under59; temporary scopes/class/observation hooks have been removed.
   `chat-photo-process` and its Android 17 variant isolate the existing private
   and group queued-photo process protocols. Complete `chat-images` and full
   scopes retain both, along with picker/normalization and image storage checks.
   The existing120second per-process-phase deadline and original identity/raw
   Relay/history/photo-pixel/restoration assertions remain. Before/after native
   and all-root Compose observations diagnose history visibility; focused passes
   never replace complete acceptance.
   `private-push-dismissal` and its Android17 variant isolate the existing physical
   private worker notification dismissal method after a retained full-suite
   failure. Its existing180second class bound and5second dismissal/active-state
   goals stay unchanged. Full/Chat alert scopes keep the original eleven-case
   command and all recovery/group gates. Best-effort flag/bounds/gesture diagnostics
   distinguish the actual notification from an ineffective gesture; they do not
   replace physical dismissal or prove a cause.
   `social-push-dismissal` and its Android17 variant isolate the existing physical
   social reply dismissal method after a retained full10 failure. Its180second
   bound and original five-second disappearance/active-state goals remain. Full
   and social-push scopes retain all11 original methods and their unchanged class
   bound. Best-effort flags/bounds/gesture observations and an unmodified in-scope
   failure capture distinguish actual clearability from gesture or shade state;
   a focused pass is not complete acceptance.
   For conversation62, `conversation-viewport` and its Android17 variant retain
   cached private opening, real private receipt/reading and group receipt/reading
   as separate180second classes. The original group reading method retains130%;
   an additive group-polish class covers100/200% with the same signed history and
   reading goals. Private opening covers100/130/200%. All include actual
   Details/menu/IME checks in both themes. `conversation-send` and
   its Android17 variant isolate explicit own sends from older history in a new
   separate180second class; full Chat retains it alongside all five reading
   classes. The additive filtering class uses actual Settings/personal Block and
   Unblock actions on mixed-author protected history, preserving an older anchor
   without inventing New messages. Symmetric `conversation-filtering` scopes
   isolate that class with its own180second bound. Original methods, protocol/cache/identity goals and request bounds
   remain. Actual menus/Details replace former inline control operators; negative
   menu assertions require a positively opened popup. Owned queue jobs are stopped
   before fixture restoration. Focused successes do not establish full acceptance.
   For composer61, `composer-focus` and its Android17 variant isolate the actual
   writing hierarchy,130% Light/Dark system-IME and exact local-return journey.
   Its separate180second class bound also remains in full Social. Existing
   post/media/queue/policy/process assertions and deadlines are unchanged.
   `composer-draft` and its Android17 variant isolate saved local draft versus
   later unsaved edits and exact Back/Save return at130% in both themes. Full
   Social also retains this separate180second class and the existing focus class.
   `composer` and its Android17 variant run both existing focus/draft classes,
   each retaining its own180second bound. Full Social still runs both directly.
   Focused success is not complete composer or full-app acceptance.
   For frame58, `app-frame-viewport` and its Android17 variant isolate the larger-
   text matrix; complete frame/full scopes retain the entire existing frame class.
   Display/font matrices that explicitly recreate the Home Activity use
   `recreateHomeViewport` in `PostViewportFixture.kt`: it requests recreation on
   the current main-thread instance and requires a focused replacement with the
   expected width/font/Home state inside the original15second readiness bound.
   `app-frame-motion` and its Android17 variant run a separate plain native class
   with its own180second bound and no Compose rule. It exercises real platform
   animator scale1/0, reminder persistence and navigation, retaining original
   recordings, decoded full frames and timestamps for explicit visual inspection.
   `app-frame-motion-zero` and its Android17 variant diagnose the existing zero-
   scale method in a fresh instrumentation process. Paired normal/zero cases
   remain in complete motion/frame/full scopes. Fresh-only proof never replaces
   changing preferences between Activity lifetimes in the same process.
   A functional PASS does not establish motion acceptance. Complete frame/full
   scopes retain both classes. Settings/state restoration follows Activity closure.
   `app-frame-reading` and its Android17 variant isolate a separate180second
   scrolled-feed -> Chat -> feed -> recreation case. Complete frame/full scopes
   retain this case as well; the prior class deadlines and assertions stay intact.
   For the isolated queued-action viewport tracer, `chat-viewport` and
   `chat-viewport-android17` run only the existing private and group cancellation cases.
   This avoids repeating unrelated queue cases on each viewport correction;
   `chat-queue-group`, complete queue and final full scopes retain all cases.
   Per-assertion deadlines and the180second focused class bound stay explicit.
   API37 disposable emulators exclude only the exact installed Digital Wellbeing
   package after a retained unrelated-system crash interrupted window focus.
   Presence/disable state is recorded; Red Square crashes and ANRs remain failures.
   This does not change physical-phone state or establish device compatibility.
   `group-push` and `group-push-android17` isolate the actual group wake receiver
   during development. Full and `chat-alerts` scopes retain all existing private/
   ordinary alert assertions and process recovery, plus a separate group class
   with its own unchanged180second class bound and the real group three-process
   recovery protocol. Private process class/method identities and its own host
   gate remain. Both recovery gates require the same persisted worker UUID,
   three distinct PIDs and zero expired-gateway requests, with each existing
   method/request deadline unchanged. This avoids repeating unrelated Chat alert
   cases for each group correction; focused proof is not full acceptance.
   `chat-push-capacity` and its Android17 scope isolate the actual Settings/signed
   binding capacity journey, with a separate180second class bound. Full and
   `chat-alerts` retain the original eleven-case command/private recovery and add
   this independent class, rather than widening that command's deadline.
   `private-push-mute` and its Android17 scope isolate the actual private muted
   pending receipt under unavailable optional bookkeeping. Its separate180second
   class is added to full/Chat scopes; the original eleven-case command and both
   process gates keep their existing identities, assertions and deadlines.
   `wallet-design` and its Android17 variant isolate90's real task-header/review
   checks,320/412dp account matrices and actual normal/zero motion, each class180s.
   Complete Social includes these checks before the unchanged transfer/PIN/IME
   and actual process-recovery gates. `wallet-redesign` and its Android17 variant
   additionally run original appearance, transfer, export/auth/process, backup,
   import/risk and storage/process checks at their existing deadlines. Controlled
   balances never imply public payment delivery.94 retains final complete-source
   application and signed-update/publication acceptance.
   Push automation runs core tests, APK assembly (including release) and lint.
   Dispatch focused device runs during development and one full Android 10/17
   run for final acceptance. The full harness includes the local social receipt/tap/
   worker cases and both social process-recovery checks; focused scopes remain
   available during development. These controlled checks do not establish Google
   delivery. A successful push source check is not runtime acceptance.
   Avoid duplicating full device runs on every interim commit. For private Chat
   reaction/reply slices, `chat-actions` and `chat-actions-android17` run the
   action UI class only. `chat-ui` retains history plus actions and actual
   process recovery; final full scopes retain all checks.
   `private-history-viewport` and its Android17 variant isolate four existing
   private-history methods for native/all-root diagnosis. They share the original
   180second class bound. Ordinary `chat-ui` and full keep both complete classes
   and process recovery; the diagnostic scope is not complete acceptance.
   If production source is unchanged and one SDK has passed full verification,
   a test-fixture correction can run the outstanding SDK's full scope. It runs
   release assembly/lint and the entire device suite; record both runs, unchanged
   acceptance assertions and production source equivalence. Production changes
   require fresh full acceptance on both versions.
   If a full run has completed every application class, protected recovery and
   public-read gate, but fails only in the later observer of immutable public
   preview updates or final diagnostic, retain that failed run with its actual
   conclusion. A fixture-only observer correction may finish those tail checks
   in `release-tail` or `release-tail-android17`, which also runs core/release/lint. Record both
   runs, prove unchanged production and application assertions, and review the
   combined complete evidence. The original failed run never becomes SUCCESS.
   This exception does not cover application failures, missing application gates,
   changed production, or weakened acceptance assertions.
   Alternatively, dispatch `full-android10` and `full-android17` for the same
   commit concurrently. Each runs source/core/release/lint and the complete
   selected SDK suite, mapped to the harness's `full` scope. Record and inspect
   both runs, including separately enabled public reads, before acceptance.
   Full Android10 and Android17 dispatch each use three isolated matrix jobs: chat (appearance,
   Social push and all Chat/push/recovery checks), social (browse/post/media/profile/
   controls/payment/notifications and their recovery) and wallet (export/import/
   storage/feed/public reads/compatibility/update/final diagnostic). All three jobs
   must succeed at the same source. Optional `android17_16kb=true` selects the
   explicit x86_64 16 KB image and requires actual16384-byte pages before tests;
   default targets/scopes remain unchanged. `main_reference_version=35` can pair
   current ordinary35 with performance36; default29 keeps its independent hash.
   Optional `diagnostic_partition` narrows a whole-SDK dispatch to one existing
   partition to reproduce its unchanged suite prefix. It is diagnostic only:
   default `all` retains the three-job matrix, and the frozen complete verifier
   rejects a one-job result. It changes no class, assertion or runtime deadline.
   Optional `diagnostic_stop_after=feed-reading` stops that diagnostic Social
   prefix immediately after the target class and records its partial scope.
   Ordinary dispatches leave it empty and retain all completion/recovery goals.
   Each partition retains a distinct named artifact and a
   partition-complete marker. Their combined original class/test identities must
   cover the accepted complete suite, including API-specific cases. A passing
   partition alone is never full acceptance. Focused and combined full scopes
   retain their existing dispatch. Android10 uses the same partition boundaries
   starting with57, preserving the complete473 pre57 identities, API-specific
   Profile assumption and all recovery/public-read/tail gates. Additive ticket
   tests extend the independent catalog before final execution. The union must
   match that catalog exactly; changing artifact location does not exclude a goal. This follows an actual75minute Android17 timeout with
   missing wallet/tail gates, not an application acceptance failure. Application
   assertions, class/request deadlines and production are unchanged.
   Wallet-flow verification also runs `WalletFlowViewportPreviewTest` after the
   focused transfer cases. It visits import risk, receive address/QR and payment
   entry at 130% and 200% on a 320dp viewport in both themes, observes the actual
   IME in the focused dialog window, and confirms IME actions never send. Full
   Social retains this class. The pinned TalkBack scope also reads the reviewed
   recipient, amount, fee and selected node through the real speech engine;
   private keys are never included in either class's captures.
   Complete full scopes automatically enable their existing public-read gates;
   focused scopes keep their explicit opt-in. If a completed full dispatch omitted
   that option before this guard existed, the only permitted deficit is exactly
   OwnerLiveFeedTest in live-owner-feed.txt and live-official-feed.txt plus
   PublicPrivateChatReadTest in public-chat.txt. Run the unchanged existing feed
   (public_feed_read=true) and chat-public scopes on each affected SDK. Every main
   and supplemental job must succeed. Prove identical application, tests, harness,
   workflow, build configuration and pinned reference inputs across those executing
   sources. Bind all supplemental goal logs, readiness data and captures to the
   original runs/files; retain incidental repeated feed checks separately and
   require them to pass. The canonical union must still match the independently
   frozen full catalog and completion/recovery totals exactly, with no other
   deficit, new exclusion or unexpected assumption. Describe acceptance as full
   partitioned verification plus separately executed public-read gates, never as
   those gates having run in the initial dispatch. This bounded assembly is not
   the failed-observer tail exception and cannot waive any application failure.
   Full-suite jobs use a 120-minute aggregate ceiling for split SDK partitions
   and the combined `full` scope. The Android 10 and 17 Chat partitions have
   150 minutes to allow for SDK provisioning and the final native evidence upload.
   Android 17 Chat run48138092392 hit its former 120-minute job ceiling.
   Source and focused jobs retain 60 minutes.
   The expanded211-class catalog plus SDK/tool provisioning exhausted the old
   75-minute ceiling in M Android10 Chat run42232393578. GitHub cancelled that
   job before final private-Chat recovery; it remains incomplete, not a pass.
   Application, request, assertion, class and process-test deadlines remain
   unchanged. This aggregate ceiling is not a runtime acceptance claim.
4. Ensure `code-review` sees the actual changes. Its upstream default compares
   committed `HEAD` against a fixed base, so make an interim implementation
   commit before that review if needed. An empty committed diff is not a review
   of working-tree changes. Fix findings and review the fixes before declaring done.
5. Record verification evidence, a commit reference and any limits in the ticket.
   Close it only when its acceptance criteria are satisfied; upstream `implement`
   alone does not close tickets. Report the next ready ticket.
6. Produce a phone review build when that delivery path exists and the requested
   work includes it. Until then, explicitly report that no APK is available.

Review subagents used by the upstream `code-review` skill are allowed. They do
not implement several tickets concurrently. `implement-spec` is installed as
part of the stable upstream set, but its concurrent implementation mode is not
selected for this project; use `implement` one ticket at a time.

Pushing a branch, publishing review builds and merging follow the owner's
instructions for that task. Store submission and production node operations
require explicit authorization. Repo initialization and the initial push are
authorized by the bootstrap request.

## Retrospectives

Use `retro` after a substantial delivery or a session that exposed recurring
friction. Improve the environment that caused the problem: navigation pointers,
available diagnostics and deterministic checks where appropriate. Keep changes
to this repository unless the owner explicitly broadens their scope.

## Configuration and current artifacts

- [Issue tracker](agents/issue-tracker.md): GitHub specs, tickets and dependencies.
- [Triage labels](agents/triage-labels.md): upstream default role vocabulary.
- [Domain docs](agents/domain.md): one glossary and qualifying ADRs.
- [Current handoff](handoffs/IMPLEMENTATION.md): authorized sequential delivery and current evidence pointers.

Skills in this repo are available for discovery on the next session/turn. If an
agent does not surface project-local skills automatically, `AGENTS.md` provides
the file-reading fallback.

Issue64 extends the same controlled native UI seam with `profile-keyboard`
(and Android17 variant), one180s class exercising physical Tab/D-pad input,
focus order and history selection. Real selected-tab speech is additive to the
existing pinned `status-talkback` journey through TalkBackProfilePreviewTest,
also180s. It requires completed English engine synthesis and native focus,
not a semantics-only or physical-audibility claim. Complete Social includes
keyboard testing; complete Chat retains the actual TalkBack group. Existing
classes, identities, assertions, deadlines and tool/engine pins remain required.

Ticket #108 adds focused `vault-rule-review` and `vault-rule-review-android17` scopes for the existing owned document intake/review journey with access presets and source validation. They keep its 180-second class limit and 5/15-second state deadlines. The complete upload scope retains the same case. These are isolated provider/peer checks, not public upload acceptance.

Ticket #108 adds `vault-key-reservation` and `vault-key-reservation-android17` for the native encrypted whole-key reservation, reopening, uncertainty and node-isolation boundary. The 180-second native case uses existing owned peer/document/account fixtures and performs no public writes. The ordinary wallet scope includes this case additively;115 must freeze the expanded catalogue before its full-app proof.

The `vault-advanced` / `vault-advanced-android17` diagnostic scopes group the existing key-reservation, custom-access and upload-rule-review cases without changing their deadlines. They avoid rebuilding the same source for each class; until the remaining108 cases and inherited regressions are included, this diagnostic group is not whole-ticket acceptance.

Ticket108 adds `vault-key-transfer` and `vault-key-transfer-android17` for the permanent whole-key native review/recovery journey. The new owned-fixture case retains180s class,15s ownership/review and5s modal-transition limits. Both advanced diagnostic and ordinary wallet scopes include it additively;115 must include it when freezing the expanded full-app catalogue.

The ticket108 permanent-key class additionally verifies real Android device authentication, retained uncertainty after an owned peer closes, Activity recreation, and exact read-only inclusion recovery without a second broadcast. Its class remains180s; first submission uses the existing25s financial action goal and ownership/recovery checks retain15s. The received synthetic block is independently anchored to the WASM layout, with fresh test header/payload observations; no live funds or provider writes are exercised.

Ticket108 adds `vault-rental-master` and `vault-rental-master-android17` for native rental-preset review, real PIN, master mint/upload and original-creator offline retrieval/exact document export. The case retains180s,25s financial-action and15s file/ownership limits; modal transitions retain5s. The advanced diagnostic and ordinary wallet scopes include it additively. Its owned provider checks the original master commitment and independently evaluated creator role; actual Store checkout remains114.

The `vault-advanced-viewport` / `vault-advanced-viewport-android17` scopes exercise Access, Rules and Permanent transfer in three180s native classes. Each uses the existing real320/412dp ×1.0/1.3/2.0font ×Light/Dark12-cell sweep,48dp actions, original5/15s UI bounds, and real zero-motion settings with observed window scale and exact restoration. Functional advanced cases retain normal motion. Both advanced and ordinary wallet scopes include the new classes;115 must freeze all added outputs before its full proof.

Ticket114 adds `store-rental-creation` and `store-rental-access` (plus Android17
variants) at the existing native UI/system-PIN/owned Store-Vault/document seams.
Each class retains180s,25s financial,15s ownership/navigation and5s modal goals.
Complete seller/purchase and Wallet scopes include them additively. Entry-only
proofs do not establish complete rental delivery, service activation or live rights.
