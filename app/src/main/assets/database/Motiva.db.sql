BEGIN TRANSACTION;
CREATE TABLE IF NOT EXISTS "android_metadata" (
	"locale"	TEXT
);
CREATE TABLE IF NOT EXISTS "learning_paths" (
	"path_id"	INTEGER,
	"user_email"	TEXT NOT NULL,
	"target_language"	TEXT NOT NULL,
	"native_language"	TEXT NOT NULL,
	"learning_goal"	TEXT NOT NULL,
	"time_availability"	TEXT NOT NULL,
	"skills_focus"	TEXT NOT NULL,
	"experience_level"	TEXT NOT NULL,
	"created_at"	DATETIME DEFAULT CURRENT_TIMESTAMP,
	PRIMARY KEY("path_id" AUTOINCREMENT),
	FOREIGN KEY("user_email") REFERENCES "users"("email")
);
CREATE TABLE IF NOT EXISTS "user_levels" (
	"level_id"	INTEGER,
	"user_email"	TEXT NOT NULL,
	"calculated_level"	TEXT NOT NULL,
	"created_at"	DATETIME DEFAULT CURRENT_TIMESTAMP,
	PRIMARY KEY("level_id" AUTOINCREMENT),
	FOREIGN KEY("user_email") REFERENCES "users"("email")
);
CREATE TABLE IF NOT EXISTS "users" (
	"id"	INTEGER,
	"name"	TEXT NOT NULL,
	"email"	TEXT NOT NULL UNIQUE,
	"password"	TEXT NOT NULL,
	"created_at"	DATETIME DEFAULT CURRENT_TIMESTAMP,
	PRIMARY KEY("id" AUTOINCREMENT)
);
INSERT INTO "android_metadata" VALUES ('en');
INSERT INTO "learning_paths" VALUES (1,'khaldiaboutaiba@gmail.com','English','French','Studies','30min','Listening','A1','2025-11-23 20:26:50');
INSERT INTO "learning_paths" VALUES (2,'khaldiaboutaiba@gmail.com','English','Arabic','Work','30min','Listening','A1','2025-11-23 20:28:09');
INSERT INTO "learning_paths" VALUES (3,'khaldiaboutaiba@gmail.com','French','English','Work','30min','Listening','A1','2025-11-23 21:10:57');
INSERT INTO "user_levels" VALUES (1,'khaldiaboutaiba@gmail.com','A1','2025-11-23 20:26:50');
INSERT INTO "user_levels" VALUES (2,'khaldiaboutaiba@gmail.com','A1','2025-11-23 20:28:09');
INSERT INTO "user_levels" VALUES (3,'khaldiaboutaiba@gmail.com','A1','2025-11-23 21:10:57');
INSERT INTO "users" VALUES (1,'Khaldia','khaldiaboutaiba@gmail.com','1234kh','2025-11-23 20:26:11');
COMMIT;
