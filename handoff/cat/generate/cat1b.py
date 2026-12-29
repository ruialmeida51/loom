import os
os.chdir('/home/user/loom-cat/shared/games/catrunner/src/commonMain/kotlin/com/eyther/lumbridge/games/catrunner/domain/level')
t=open('KnownPieces.kt').read()
t=t.rstrip()[:-1]+"\n    val tiers: List<List<LevelPiece>> = listOf(easy, fair, hard, hardest)\n}\n"; open('KnownPieces.kt','w').write(t)
t=open('IdeaPieces.kt').read()
t=t.rstrip()[:-1]+"\n    val ideas: List<List<LevelPiece>> = listOf(\n        ledges,\n        washing,\n        pigeons,\n        dashes,\n        awnings,\n        chimneys,\n    )\n}\n"; open('IdeaPieces.kt','w').write(t)
