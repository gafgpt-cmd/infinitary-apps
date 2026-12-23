import type { ContractDependency } from "./unit-reach-links.ts";

/**
 * Each owner split out of a file, with the file it came from. `directUnitReach`
 * reads an edit to an owner as an edit to that file too, so the owner selects
 * every test an edit to the file selects now, a reader added after the split
 * included. A fixed list of the file's readers went out of step whenever a
 * change added one, and failed a batch that combined the two (INF-16913).
 */
export const SPLIT_OWNERS: ReadonlyArray<{ owners: readonly string[]; from: string }> = [
  // The moves to another computer, split out of `TaskMoves`, which only taskMoves.ts imports.
  { owners: ["src/core/orchestrator/computerMoves.ts"], from: "src/core/orchestrator/taskMoves.ts" },
  // The link writes, split out of `TaskGraph`, which only taskGraph.ts imports.
  { owners: ["src/core/tasks/taskLinkWrites.ts"], from: "src/core/tasks/taskGraph.ts" },
  // The owners split out of `ChangePresentations`, a hub over `TWO_HOP_IMPORTER_CAP`.
  {
    owners: [
      "src/core/orchestrator/storyAttachments.ts",
      "src/core/orchestrator/storyHostWords.ts",
      "src/core/orchestrator/storyRetainedMedia.ts",
    ],
    from: "src/core/orchestrator/changePresentations.ts",
  },
  // The owners split out of `TaskDeliveries`, a hub over `TWO_HOP_IMPORTER_CAP`.
  {
    owners: ["src/core/tasks/afterMergeSteps.ts", "src/core/tasks/mergeClick.ts"],
    from: "src/core/tasks/taskDeliveries.ts",
  },
  // The placed-session owner, which only CrewSupervisor imports.
  {
    owners: ["src/core/orchestrator/crewSessionPlacement.ts"],
    from: "src/core/orchestrator/crewSupervisor.ts",
  },
  // The claims, split out of `LoadLine`, which only loadLine.ts imports.
  { owners: ["src/core/placed/loadClaims.ts"], from: "src/core/placed/loadLine.ts" },
  // The moves and artifact writes, split out of `PlacedCopies`, which only placedCopies.ts imports.
  {
    owners: ["src/core/placed/placedMoves.ts", "src/core/placed/placedArtifactWrites.ts"],
    from: "src/core/placed/placedCopies.ts",
  },
  // The reply side of a card, which only cardActions.ts imports.
  { owners: ["src/core/orchestrator/cardReplies.ts"], from: "src/core/orchestrator/cardActions.ts" },
  // The sent writes, split out of `GithubGatewayService`, which only githubGateway.ts imports.
  { owners: ["src/core/orchestrator/sentWrites.ts"], from: "src/core/orchestrator/githubGateway.ts" },
  // These rows themselves, split out of the links file, which alone imports them.
  { owners: ["scripts/unit-reach-split-links.ts"], from: "scripts/unit-reach-links.ts" },
];

/** Tests a split owner selects beyond those of the file it came from. */
export const SPLIT_OWNER_DEPENDENCIES: ReadonlyArray<ContractDependency> = [
  // The work-mode self-update owner split out of src/core/helper/run.ts is
  // imported by run.ts alone, so the update, restart and package tests that
  // boot a helper through tests/helpers/computerUpdateWorld.ts lie three hops away.
  {
    owns: (path) => path === "src/core/helper/runUpdates.ts",
    readers: [
      "src/core/devices/computerRestart.test.ts",
      "src/core/devices/computerUpdate.test.ts",
      "src/core/devices/computerUpdateDownload.test.ts",
      "src/core/devices/computerUpdateTrial.test.ts",
      "src/core/devices/computerUpdateLimit.test.ts",
      "src/core/devices/packageConnectionUpdate.test.ts",
      "src/core/devices/packageKeptCopy.test.ts",
      "src/core/devices/packageWorkerUpdate.test.ts",
    ],
  },
  // The after-merge tests reach the owners split out of `TaskDeliveries`
  // through it from three hops away.
  {
    owns: (path) =>
      path === "src/core/tasks/afterMergeSteps.ts" || path === "src/core/tasks/mergeClick.ts",
    readers: [
      "src/core/batches/line.test.ts",
      "src/core/orchestrator/changePublication.test.ts",
      "src/core/orchestrator/firstmateAgent.turns.test.ts",
      "src/core/orchestrator/hostOps.test.ts",
      "src/core/orchestrator/ownBatchAfterMerge.test.ts",
      "src/core/orchestrator/settleFeed.test.ts",
      "src/core/orchestrator/starts.classify.test.ts",
      "src/core/orchestrator/taskMoves.test.ts",
      "src/core/orchestrator/taskTitles.test.ts",
      "src/core/tasks/afterMergeSteps.test.ts",
    ],
  },
];
