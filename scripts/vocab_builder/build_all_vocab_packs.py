import json
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent.parent
SCRIPTS_DIR = ROOT / "scripts"
ASSETS_DIR = ROOT / "app" / "src" / "main" / "assets"

sys.path.insert(0, str(SCRIPTS_DIR))
sys.path.insert(0, str(Path(__file__).resolve().parent))

import generate_vocab_packs_a1_b1 as base_a1_b1  # noqa: E402
import generate_vocab_packs_advanced as base_adv  # noqa: E402
from expansion_a1_b1 import (  # noqa: E402
    EXTRA_WORDS_A1_B1,
    NEW_TOPICS_A1,
    NEW_TOPICS_A2,
    NEW_TOPICS_B1,
)
from expansion_b2_c2 import (  # noqa: E402
    EXTRA_WORDS_B2_C2,
    NEW_TOPICS_B2,
    NEW_TOPICS_C1,
    NEW_TOPICS_C2,
)
from expansion_exams import (  # noqa: E402
    EXTRA_WORDS_EXAMS,
    NEW_TOPICS_IELTS,
    NEW_TOPICS_TOEIC,
)


LEVEL_META = {
    "A1": ("vocab_a1.json", "Nền tảng Giao tiếp (A1)", "Từ vựng cốt lõi hằng ngày cho người mới bắt đầu."),
    "A2": ("vocab_a2.json", "Sơ Trung Cấp (A2)", "Mở rộng giao tiếp du lịch, mua sắm, nấu ăn, thể thao và cụm động từ."),
    "B1": ("vocab_b1.json", "Trung Cấp (B1)", "Từ vựng công việc, công nghệ, môi trường, tài chính cá nhân và cụm động từ cốt lõi."),
    "B2": ("vocab_b2.json", "Trung Cao Cấp (B2)", "Từ vựng sự nghiệp, đổi mới, lãnh đạo, pháp luật, đô thị và thành ngữ B2."),
    "C1": ("vocab_c1.json", "Cao Cấp Học Thuật (C1)", "Từ vựng chính sách, nghiên cứu phản biện, kinh tế, ngoại giao và văn phong học thuật."),
    "C2": ("vocab_c2.json", "Tinh Thông Ngôn Ngữ (C2)", "Sắc thái hùng biện, triết học, ngoại giao cấp cao, phê bình nghệ thuật và thành ngữ bản xứ."),
    "IELTS": ("vocab_ielts.json", "Luyện thi IELTS Academic", "Từ vựng và collocation trọng tâm cho IELTS Reading, Listening, Writing và Speaking."),
    "TOEIC": ("vocab_toeic.json", "Luyện thi TOEIC Công sở", "Từ vựng và collocation thực chiến cho môi trường doanh nghiệp, đàm phán, tài chính và vận hành."),
}

NEW_TOPICS_BY_LEVEL = {
    "A1": NEW_TOPICS_A1,
    "A2": NEW_TOPICS_A2,
    "B1": NEW_TOPICS_B1,
    "B2": NEW_TOPICS_B2,
    "C1": NEW_TOPICS_C1,
    "C2": NEW_TOPICS_C2,
    "IELTS": NEW_TOPICS_IELTS,
    "TOEIC": NEW_TOPICS_TOEIC,
}


def merge_extra_words(topic, extra_map):
    tid = topic["topicId"]
    words = [dict(item) for item in topic["words"]]
    for item in words:
        item.setdefault("collocation", "")
        item.setdefault("collocationVi", "")
        item.setdefault("imageUrl", "")
    extras = extra_map.get(tid, [])
    existing_keys = {item["word"].strip().lower() for item in words}
    for extra in extras:
        key = extra["word"].strip().lower()
        assert key not in existing_keys, f"Duplicate extra word '{key}' in topic {tid}"
        existing_keys.add(key)
        words.append(dict(extra))
    out = dict(topic)
    out["words"] = words
    return out


def main():
    extra_all = {}
    extra_all.update(EXTRA_WORDS_A1_B1)
    extra_all.update(EXTRA_WORDS_B2_C2)
    extra_all.update(EXTRA_WORDS_EXAMS)

    topics_by_level = {lvl: [] for lvl in LEVEL_META}

    # 1. Pull all 38 existing curated topics in canonical order so existing topicIds stay 100% preserved
    for pack in base_a1_b1.PACKS:
        lvl = pack["level"]
        for topic in pack["topics"]:
            topics_by_level[lvl].append(merge_extra_words(topic, extra_all))

    for pack in base_adv.B1_C2_PACKS + [base_adv.IELTS_PACK, base_adv.TOEIC_PACK]:
        lvl = pack["level"]
        for topic in pack["topics"]:
            topics_by_level[lvl].append(merge_extra_words(topic, extra_all))

    # 2. Append all 24 brand-new curated topics
    for lvl, new_topics in NEW_TOPICS_BY_LEVEL.items():
        for topic in new_topics:
            topics_by_level[lvl].append(merge_extra_words(topic, {}))

    seen_topic_ids = set()
    seen_titles = set()
    grand_topics = 0
    grand_words = 0

    for lvl, (filename, title_vi, desc_vi) in LEVEL_META.items():
        level_topics = topics_by_level[lvl]
        assert len(level_topics) >= 6, f"Expected >=6 topics for {lvl}, got {len(level_topics)}"
        level_words = 0

        for topic in level_topics:
            tid = topic["topicId"]
            title_key = topic["titleVi"].strip().lower()
            assert tid not in seen_topic_ids, f"Duplicate topicId {tid}"
            assert title_key not in seen_titles, f"Duplicate titleVi {topic['titleVi']}"
            seen_topic_ids.add(tid)
            seen_titles.add(title_key)
            topic["level"] = lvl

            words = topic["words"]
            assert len(words) == 20, f"Expected 20 words in {tid}, got {len(words)}"
            seen_words = set()
            for item in words:
                wkey = item["word"].strip().lower()
                assert wkey and wkey not in seen_words, f"Duplicate/empty word '{wkey}' in {tid}"
                seen_words.add(wkey)
                item["level"] = lvl
                item["topicId"] = tid
                for field in ("word", "phonetic", "partOfSpeech", "meaningVi", "exampleEn", "exampleVi", "level", "topicId", "imageQuery"):
                    assert str(item[field]).strip(), f"Empty {field} for '{wkey}' in {tid}"
                if lvl in ("B2", "C1", "C2", "IELTS", "TOEIC"):
                    assert str(item.get("collocation", "")).strip(), f"Empty collocation for '{wkey}' in {tid}"
                level_words += 1

        payload = {
            "version": 2,
            "packs": [
                {
                    "level": lvl,
                    "titleVi": title_vi,
                    "descriptionVi": desc_vi,
                    "topics": level_topics,
                }
            ],
        }
        out_path = ASSETS_DIR / filename
        out_path.write_text(json.dumps(payload, ensure_ascii=False, indent=2), encoding="utf-8")
        grand_topics += len(level_topics)
        grand_words += level_words
        print(f"Generated {filename:18s}: {len(level_topics):2d} topics, {level_words:3d} words")

    print(f"TOTAL: {len(LEVEL_META)} level files, {grand_topics} unique topics, {grand_words} curated words.")


if __name__ == "__main__":
    main()
