import json
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
ASSETS_DIR = ROOT / "app" / "src" / "main" / "assets"
EXISTING_A1_B1_PATH = ASSETS_DIR / "vocab_packs_a1_b1.json"


def w(
    word,
    phonetic,
    pos,
    meaning_vi,
    ex_en,
    ex_vi,
    image_query,
    collocation="",
    collocation_vi="",
    image_url="",
):
    return {
        "word": word,
        "phonetic": phonetic,
        "partOfSpeech": pos,
        "meaningVi": meaning_vi,
        "collocation": collocation,
        "collocationVi": collocation_vi,
        "exampleEn": ex_en,
        "exampleVi": ex_vi,
        "imageQuery": image_query,
        "imageUrl": image_url,
    }


B1_C2_PACKS = [
    {
        "level": "B1",
        "titleVi": "Nâng cao Giao tiếp & Công việc (B1+)",
        "descriptionVi": "Mở rộng từ vựng B1 về kỹ năng nghề nghiệp và tiếp nhận thông tin.",
        "topics": [
            {
                "topicId": "b1_career_skills",
                "titleVi": "Kỹ năng Nghề nghiệp (B1)",
                "iconName": "work",
                "colorHex": "#0284C7",
                "words": [
                    w("deadline", "/ˈdedlaɪn/", "noun", "hạn chót", "We stayed focused to meet the Friday deadline.", "Chúng tôi tập trung để kịp hạn chót thứ Sáu.", "calendar deadline mark", "meet a deadline", "đáp ứng hạn chót"),
                    w("teamwork", "/ˈtiːmwɜːk/", "noun", "làm việc nhóm", "Strong teamwork solved the design problem faster.", "Tinh thần làm việc nhóm tốt giúp giải quyết vấn đề thiết kế nhanh hơn.", "team collaborating desk", "effective teamwork", "làm việc nhóm hiệu quả"),
                    w("feedback", "/ˈfiːdbæk/", "noun", "phản hồi; góp ý", "Ask your mentor for constructive feedback on the draft.", "Hãy xin cố vấn góp ý mang tính xây dựng cho bản nháp.", "mentor giving feedback", "constructive feedback", "phản hồi mang tính xây dựng"),
                    w("presentation", "/ˌpreznˈteɪʃn/", "noun", "bài thuyết trình", "She practiced her slides before the presentation.", "Cô ấy luyện tập slide trước buổi thuyết trình.", "business presentation slide", "deliver a presentation", "trình bày bài thuyết trình"),
                    w("schedule", "/ˈʃedjuːl/", "noun", "lịch trình; thời gian biểu", "Keep a flexible schedule during exam week.", "Giữ lịch trình linh hoạt trong tuần thi.", "weekly planner schedule", "tight schedule", "lịch trình dày đặc"),
                    w("responsibility", "/rɪˌspɒnsəˈbɪləti/", "noun", "trách nhiệm", "Take responsibility for checking your final report.", "Hãy chịu trách nhiệm kiểm tra báo cáo cuối cùng của bạn.", "checklist responsibility", "take responsibility", "nhận trách nhiệm"),
                    w("efficient", "/ɪˈfɪʃnt/", "adjective", "hiệu quả; năng suất", "Shorter daily reviews are more efficient than cramming.", "Ôn ngắn mỗi ngày hiệu quả hơn học dồn.", "organized workflow desk", "highly efficient", "hiệu suất cao"),
                    w("cooperate", "/kəʊˈɒpəreɪt/", "verb", "hợp tác", "Both departments cooperate closely on user research.", "Hai bộ phận hợp tác chặt chẽ trong nghiên cứu người dùng.", "hands working together", "cooperate closely", "hợp tác chặt chẽ"),
                    w("interview", "/ˈɪntəvjuː/", "noun", "cuộc phỏng vấn", "Prepare clear examples before your job interview.", "Chuẩn bị các ví dụ rõ ràng trước buổi phỏng vấn xin việc.", "job interview conversation", "attend an interview", "tham dự buổi phỏng vấn"),
                    w("skillful", "/ˈskɪlfl/", "adjective", "khéo léo; lành nghề", "Skillful time management lowers daily stress.", "Quản lý thời gian khéo léo giúp giảm căng thẳng hằng ngày.", "craftsman skillful hands", "skillful handling", "xử lý khéo léo"),
                    w("qualify", "/ˈkwɒlɪfaɪ/", "verb", "đủ điều kiện; đạt chuẩn", "You need sixty credits to qualify for the certificate.", "Bạn cần sáu mươi tín chỉ để đủ điều kiện nhận chứng chỉ.", "certificate qualification", "qualify for", "đủ điều kiện cho"),
                    w("colleague", "/ˈkɒliːɡ/", "noun", "đồng nghiệp", "Share the meeting notes with every colleague.", "Chia sẻ biên bản cuộc họp với mọi đồng nghiệp.", "office colleagues chatting", "senior colleague", "đồng nghiệp lâu năm"),
                    w("solution", "/səˈluːʃn/", "noun", "giải pháp", "Let's find a practical solution within our budget.", "Hãy tìm giải pháp thực tế trong phạm vi ngân sách.", "lightbulb problem solved", "practical solution", "giải pháp thực tế"),
                    w("organize", "/ˈɔːɡənaɪz/", "verb", "tổ chức; sắp xếp", "Organize your flashcards by topic for faster recall.", "Sắp xếp flashcard theo chủ đề để nhớ lại nhanh hơn.", "labeled folders desk", "organize systematically", "sắp xếp có hệ thống"),
                    w("reliable", "/rɪˈlaɪəbl/", "adjective", "đáng tin cậy", "Choose a reliable source when verifying grammar rules.", "Chọn nguồn đáng tin cậy khi kiểm tra quy tắc ngữ pháp.", "compass reliable guide", "reliable source", "nguồn đáng tin cậy"),
                ],
            },
            {
                "topicId": "b1_media_information",
                "titleVi": "Truyền thông & Thông tin",
                "iconName": "article",
                "colorHex": "#0D9488",
                "words": [
                    w("headline", "/ˈhedlaɪn/", "noun", "tiêu đề bài báo", "Read past the headline to understand the full context.", "Đọc kỹ hơn phần tiêu đề để hiểu trọn vẹn ngữ cảnh.", "newspaper front headline", "grab headlines", "thu hút tiêu đề báo"),
                    w("broadcast", "/ˈbrɔːdkɑːst/", "verb", "phát sóng; truyền hình", "The station will broadcast the science talk tonight.", "Đài sẽ phát sóng buổi tọa đàm khoa học tối nay.", "radio studio microphone", "live broadcast", "phát sóng trực tiếp"),
                    w("article", "/ˈɑːtɪkl/", "noun", "bài báo; bài viết", "I saved a bilingual article about urban gardens.", "Tôi đã lưu một bài viết song ngữ về vườn đô thị.", "digital news article", "feature article", "bài viết chuyên đề"),
                    w("journalist", "/ˈdʒɜːnəlɪst/", "noun", "nhà báo", "The journalist interviewed three local teachers.", "Nhà báo đã phỏng vấn ba giáo viên địa phương.", "reporter notebook pen", "investigative journalist", "nhà báo điều tra"),
                    w("publish", "/ˈpʌblɪʃ/", "verb", "xuất bản; công bố", "They publish a new vocabulary guide every month.", "Họ xuất bản cẩm nang từ vựng mới mỗi tháng.", "printing books press", "publish online", "đăng tải trực tuyến"),
                    w("comment", "/ˈkɒment/", "noun", "bình luận; nhận xét", "Leave a polite comment after reading the post.", "Hãy để lại bình luận lịch sự sau khi đọc bài viết.", "speech bubble comment", "insightful comment", "nhận xét sâu sắc"),
                    w("trend", "/trend/", "noun", "xu hướng", "Short audio lessons are a growing learning trend.", "Bài học âm thanh ngắn là một xu hướng học đang tăng.", "upward trend arrow", "current trend", "xu hướng hiện hành"),
                    w("source", "/sɔːs/", "noun", "nguồn thông tin", "Always double-check statistics from an unknown source.", "Luôn kiểm tra lại số liệu từ nguồn chưa rõ ràng.", "library reference books", "credible source", "nguồn uy tín"),
                    w("advertise", "/ˈædvətaɪz/", "verb", "quảng cáo", "Small cafes advertise local workshops on posters.", "Các quán cà phê nhỏ quảng cáo workshop địa phương trên áp phích.", "poster board street", "advertise widely", "quảng bá rộng rãi"),
                    w("podcast", "/ˈpɒdkɑːst/", "noun", "tệp âm thanh podcast", "Listening to an English podcast trains your ear.", "Nghe podcast tiếng Anh giúp luyện đôi tai của bạn.", "headphones podcast mic", "daily podcast", "podcast hằng ngày"),
                    w("audience", "/ˈɔːdiəns/", "noun", "khán giả; thính giả", "Tailor your examples to match your target audience.", "Điều chỉnh ví dụ sao cho phù hợp với khán giả mục tiêu.", "engaged lecture audience", "target audience", "khán giả mục tiêu"),
                    w("update", "/ˈʌpdeɪt/", "noun", "bản cập nhật; tin mới", "Check the evening news update for weather alerts.", "Xem bản tin cập nhật buổi tối để biết cảnh báo thời tiết.", "mobile news alert", "latest update", "cập nhật mới nhất"),
                    w("inform", "/ɪnˈfɔːm/", "verb", "thông báo; cung cấp tin", "Clear charts inform readers at a single glance.", "Biểu đồ rõ ràng truyền tải thông tin chỉ trong nháy mắt.", "infographic display", "inform the public", "thông báo tới công chúng"),
                    w("viewer", "/ˈvjuːər/", "noun", "người xem", "Every viewer noticed the crisp captions on screen.", "Mọi người xem đều chú ý phần phụ đề sắc nét trên màn hình.", "person watching screen", "regular viewer", "người xem thường xuyên"),
                    w("summarize", "/ˈsʌməraɪz/", "verb", "tóm tắt", "Try to summarize each paragraph in one sentence.", "Hãy thử tóm tắt mỗi đoạn văn trong một câu.", "highlighted summary notes", "summarize briefly", "tóm tắt ngắn gọn"),
                ],
            },
        ],
    },
    {
        "level": "B2",
        "titleVi": "Trung Cao Cấp (B2)",
        "descriptionVi": "Từ vựng B2 nâng cao về sự nghiệp, đổi mới khoa học, truyền thông và tâm lý.",
        "topics": [
            {
                "topicId": "b2_work_career",
                "titleVi": "Work & Career (Sự nghiệp)",
                "iconName": "work",
                "colorHex": "#1D4ED8",
                "words": [
                    w("ambitious", "/æmˈbɪʃəs/", "adjective", "nhiều hoài bão; tham vọng", "She set an ambitious goal to lead the regional team.", "Cô ấy đặt mục tiêu đầy hoài bão là dẫn dắt nhóm khu vực.", "mountain climber summit", "ambitious project", "dự án đầy tham vọng"),
                    w("delegate", "/ˈdelɪɡeɪt/", "verb", "ủy quyền; giao phó", "Effective managers know how to delegate routine tasks.", "Quản lý hiệu quả biết cách giao phó các công việc thường nhật.", "manager handing tasks", "delegate authority", "ủy quyền"),
                    w("collaborate", "/kəˈlæbəreɪt/", "verb", "cộng tác", "Engineers and designers collaborate throughout the sprint.", "Kỹ sư và nhà thiết kế cộng tác suốt chu kỳ phát triển.", "creative team whiteboard", "collaborate closely", "cộng tác chặt chẽ"),
                    w("competence", "/ˈkɒmpɪtəns/", "noun", "năng lực chuyên môn", "Technical competence builds trust with clients.", "Năng lực chuyên môn tạo dựng niềm tin với khách hàng.", "skilled specialist laptop", "core competence", "năng lực cốt lõi"),
                    w("productivity", "/ˌprɒdʌkˈtɪvəti/", "noun", "năng suất làm việc", "Removing distractions raised team productivity by twenty percent.", "Loại bỏ xao nhãng giúp năng suất nhóm tăng hai mươi phần trăm.", "clean focus workspace", "boost productivity", "thúc đẩy năng suất"),
                    w("negotiate", "/nɪˈɡəʊʃieɪt/", "verb", "đàm phán; thương lượng", "Both sides agreed to negotiate flexible delivery dates.", "Hai bên đồng ý đàm phán ngày giao hàng linh hoạt.", "meeting table discussion", "negotiate terms", "đàm phán điều khoản"),
                    w("promotion", "/prəˈməʊʃn/", "noun", "sự thăng chức", "His consistent mentoring earned him a well-deserved promotion.", "Việc hướng dẫn tận tâm giúp anh ấy được thăng chức xứng đáng.", "career ladder upward", "earn a promotion", "đạt được thăng tiến"),
                    w("burnout", "/ˈbɜːnaʊt/", "noun", "sự kiệt sức nghề nghiệp", "Short afternoon breaks help prevent workplace burnout.", "Nghỉ ngắn buổi chiều giúp phòng tránh kiệt sức nơi công sở.", "tired office worker rest", "prevent burnout", "ngăn ngừa kiệt sức"),
                    w("initiative", "/ɪˈnɪʃətɪv/", "noun", "sáng kiến; tính chủ động", "Taking initiative on bug fixes impressed the lead.", "Sự chủ động xử lý lỗi đã gây ấn tượng với trưởng nhóm.", "person raising hand idea", "take the initiative", "chủ động khởi xướng"),
                    w("mentor", "/ˈmentɔːr/", "noun", "người cố vấn", "Having an experienced mentor speeds up early career growth.", "Có người cố vấn giàu kinh nghiệm giúp tăng tốc phát triển sự nghiệp.", "mentor coaching junior", "career mentor", "cố vấn nghề nghiệp"),
                    w("incentive", "/ɪnˈsentɪv/", "noun", "động lực khích lệ; ưu đãi", "Learning stipends provide a strong incentive for growth.", "Trợ cấp học tập tạo động lực mạnh mẽ cho sự phát triển.", "reward badge motivation", "financial incentive", "động lực tài chính"),
                    w("resilient", "/rɪˈzɪliənt/", "adjective", "kiên cường; phục hồi nhanh", "Resilient teams adapt smoothly when priorities shift.", "Đội ngũ kiên cường thích nghi mượt mà khi ưu tiên thay đổi.", "bamboo bending wind", "remain resilient", "giữ vững sự kiên cường"),
                    w("evaluate", "/ɪˈvæljueɪt/", "verb", "đánh giá; thẩm định", "We evaluate progress quarterly against measurable milestones.", "Chúng tôi đánh giá tiến độ hằng quý theo các mốc đo lường được.", "review scorecard chart", "evaluate performance", "đánh giá hiệu suất"),
                    w("workload", "/ˈwɜːkləʊd/", "noun", "khối lượng công việc", "Automating reports balanced everyone's weekly workload.", "Tự động hóa báo cáo giúp cân bằng khối lượng công việc tuần.", "organized task board", "manageable workload", "khối lượng việc hợp lý"),
                    w("prospect", "/ˈprɒspekt/", "noun", "triển vọng; cơ hội tương lai", "Bilingual skills widen your global career prospects.", "Kỹ năng song ngữ mở rộng triển vọng nghề nghiệp toàn cầu.", "sunrise horizon future", "career prospects", "triển vọng nghề nghiệp"),
                ],
            },
            {
                "topicId": "b2_science_innovation",
                "titleVi": "Science & Innovation (Đổi mới)",
                "iconName": "science",
                "colorHex": "#0891B2",
                "words": [
                    w("breakthrough", "/ˈbreɪkθruː/", "noun", "bước đột phá", "Battery recycling saw a major scientific breakthrough this year.", "Công nghệ tái chế pin ghi nhận bước đột phá khoa học lớn năm nay.", "glowing laboratory discovery", "scientific breakthrough", "đột phá khoa học"),
                    w("hypothesis", "/haɪˈpɒθəsɪs/", "noun", "giả thuyết khoa học", "Researchers designed three trials to test their hypothesis.", "Các nhà nghiên cứu thiết kế ba thử nghiệm để kiểm chứng giả thuyết.", "lab notes experiment", "test a hypothesis", "kiểm chứng giả thuyết"),
                    w("prototype", "/ˈprəʊtətaɪp/", "noun", "nguyên mẫu thử nghiệm", "The engineers printed a lightweight drone prototype.", "Các kỹ sư đã in 3D một nguyên mẫu drone trọng lượng nhẹ.", "3d printed engineering model", "working prototype", "nguyên mẫu hoạt động"),
                    w("algorithm", "/ˈælɡərɪðəm/", "noun", "thuật toán", "The spacing algorithm schedules reviews right before forgetting.", "Thuật toán giãn cách xếp lịch ôn ngay trước khi bạn quên.", "flowchart code pattern", "adaptive algorithm", "thuật toán thích ứng"),
                    w("simulate", "/ˈsɪmjuleɪt/", "verb", "mô phỏng", "Wind tunnels simulate extreme storm conditions safely.", "Hầm gió mô phỏng an toàn điều kiện bão khắc nghiệt.", "computer 3d simulation", "simulate conditions", "mô phỏng điều kiện"),
                    w("precision", "/prɪˈsɪʒn/", "noun", "độ chính xác cao", "Laser instruments cut optical glass with remarkable precision.", "Thiết bị laser cắt kính quang học với độ chính xác ấn tượng.", "micrometer precision lens", "high precision", "độ chính xác cao"),
                    w("feasible", "/ˈfiːzəbl/", "adjective", "khả thi", "Solar microgrids are economically feasible for remote islands.", "Lưới điện mặt trời nhỏ khả thi về kinh tế cho đảo xa.", "blueprint engineering check", "technically feasible", "khả thi về kỹ thuật"),
                    w("artificial", "/ˌɑːtɪˈfɪʃl/", "adjective", "nhân tạo", "Artificial intelligence assists doctors in scanning X-rays.", "Trí tuệ nhân tạo hỗ trợ bác sĩ phân tích phim X-quang.", "neural network glowing", "artificial intelligence", "trí tuệ nhân tạo"),
                    w("experiment", "/ɪkˈsperɪmənt/", "noun", "thí nghiệm", "Every controlled experiment requires a clear baseline.", "Mọi thí nghiệm có đối chứng đều cần mốc chuẩn rõ ràng.", "chemistry glass flasks", "conduct an experiment", "tiến hành thí nghiệm"),
                    w("pioneer", "/ˌpaɪəˈnɪər/", "verb", "tiên phong mở đường", "Her team helped pioneer low-cost water filtration.", "Nhóm của cô đã góp phần tiên phong lọc nước chi phí thấp.", "explorer compass horizon", "pioneer technology", "tiên phong công nghệ"),
                    w("mechanism", "/ˈmekənɪzəm/", "noun", "cơ chế; bộ máy vận hành", "Scientists mapped the cellular mechanism behind sleep recovery.", "Các nhà khoa học lập bản đồ cơ chế tế bào đằng sau phục hồi giấc ngủ.", "interlocking precision gears", "biological mechanism", "cơ chế sinh học"),
                    w("revolutionize", "/ˌrevəˈluːʃənaɪz/", "verb", "cách mạng hóa", "Compact storage sensors revolutionized cold-chain delivery.", "Cảm biến lưu trữ nhỏ gọn đã cách mạng hóa giao vận chuỗi lạnh.", "futuristic clean lab", "revolutionize an industry", "cách mạng hóa một ngành"),
                    w("patent", "/ˈpætnt/", "noun", "bằng sáng chế", "The university filed a patent for the biodegradable coating.", "Trường đại học nộp đơn xin bằng sáng chế cho lớp phủ phân hủy sinh học.", "official patent seal", "file a patent", "đăng ký bằng sáng chế"),
                    w("compatible", "/kəmˈpætəbl/", "adjective", "tương thích", "Make sure the firmware update is compatible with older tablets.", "Đảm bảo bản cập nhật phần mềm tương thích với máy tính bảng cũ.", "puzzle pieces fitting", "fully compatible", "tương thích hoàn toàn"),
                    w("data-driven", "/ˌdeɪtə ˈdrɪvn/", "adjective", "dựa trên dữ liệu", "Data-driven decisions cut trial waste substantially.", "Quyết định dựa trên dữ liệu giúp giảm đáng kể lãng phí thử nghiệm.", "analytics dashboard screen", "data-driven approach", "cách tiếp cận dựa trên dữ liệu"),
                ],
            },
            {
                "topicId": "b2_society_media",
                "titleVi": "Xã hội & Truyền thông số",
                "iconName": "forum",
                "colorHex": "#4F46E5",
                "words": [
                    w("influence", "/ˈɪnfluəns/", "noun", "sức ảnh hưởng", "Algorithms quietly shape public influence online.", "Thuật toán âm thầm định hình sức ảnh hưởng đại chúng trên mạng.", "ripples in calm water", "exert influence", "tạo ra tầm ảnh hưởng"),
                    w("verify", "/ˈverɪfaɪ/", "verb", "xác minh; kiểm chứng", "Pause to verify sensational posts before forwarding them.", "Hãy dừng lại xác minh bài đăng giật gân trước khi chia sẻ.", "magnifying glass checkmark", "verify facts", "kiểm chứng sự thật"),
                    w("bias", "/ˈbaɪəs/", "noun", "thiên kiến; sự thiên lệch", "Comparing two reports helps uncover hidden media bias.", "So sánh hai bản tin giúp phát hiện thiên kiến truyền thông ẩn giấu.", "tilted balance scale", "confirmation bias", "thiên kiến xác nhận"),
                    w("consensus", "/kənˈsensəs/", "noun", "sự đồng thuận", "Community moderators reached a consensus on safety guidelines.", "Quản trị viên cộng đồng đạt được đồng thuận về quy tắc an toàn.", "group circle agreement", "reach a consensus", "đạt được đồng thuận"),
                    w("controversy", "/ˈkɒntrəvɜːsi/", "noun", "cuộc tranh cãi", "The sudden fee change sparked controversy among commuters.", "Việc thay đổi phí đột ngột gây tranh cãi trong giới đi lại.", "debate stage microphones", "spark controversy", "gây ra tranh cãi"),
                    w("diversity", "/daɪˈvɜːsəti/", "noun", "sự đa dạng", "Cultural diversity enriches neighborhood festivals and cuisine.", "Sự đa dạng văn hóa làm phong phú lễ hội và ẩm thực địa phương.", "diverse people smiling", "cultural diversity", "đa dạng văn hóa"),
                    w("integrate", "/ˈɪntɪɡreɪt/", "verb", "hội nhập; tích hợp", "Community libraries help newcomers integrate faster.", "Thư viện cộng đồng giúp người mới chuyển đến hòa nhập nhanh hơn.", "bridge connecting city", "integrate into society", "hòa nhập xã hội"),
                    w("phenomenon", "/fəˈnɒmɪnən/", "noun", "hiện tượng", "Micro-learning apps became a global study phenomenon.", "Ứng dụng học vi mô trở thành một hiện tượng học tập toàn cầu.", "northern lights sky", "social phenomenon", "hiện tượng xã hội"),
                    w("perspective", "/pəˈspektɪv/", "noun", "góc nhìn; lăng kính", "Travel offers a fresh perspective on everyday habits.", "Du lịch mang lại góc nhìn mới mẻ về thói quen hằng ngày.", "view from mountain lookout", "broaden perspective", "mở rộng góc nhìn"),
                    w("stereotype", "/ˈsteriətaɪp/", "noun", "định kiến khuôn mẫu", "Authentic stories challenge outdated cultural stereotypes.", "Những câu chuyện chân thực phá vỡ định kiến văn hóa lỗi thời.", "breaking box label", "challenge stereotypes", "thách thức định kiến"),
                    w("transparent", "/trænsˈpærənt/", "adjective", "minh bạch", "Platforms should stay transparent about sponsored content.", "Các nền tảng cần minh bạch về nội dung được tài trợ.", "clear glass cube", "transparent policy", "chính sách minh bạch"),
                    w("misleading", "/ˌmɪsˈliːdɪŋ/", "adjective", "gây hiểu lầm", "Cropped charts often convey a misleading impression.", "Biểu đồ bị cắt xén thường tạo ấn tượng gây hiểu lầm.", "twisted signpost arrow", "misleading claim", "tuyên bố gây hiểu nhầm"),
                    w("digital literacy", "/ˌdɪdʒɪtl ˈlɪtərəsi/", "noun", "năng lực số", "Schools now teach digital literacy alongside reading.", "Trường học nay giảng dạy năng lực số song song với kỹ năng đọc.", "student evaluating tablet", "build digital literacy", "xây dựng năng lực số"),
                    w("interact", "/ˌɪntərˈækt/", "verb", "tương tác", "Learners interact through weekly speaking challenges.", "Người học tương tác qua các thử thách nói hằng tuần.", "connected speech lines", "interact actively", "tương tác tích cực"),
                    w("engagement", "/ɪnˈɡeɪdʒmənt/", "noun", "sự gắn kết; tương tác", "Meaningful questions drive higher reader engagement.", "Câu hỏi ý nghĩa tạo mức độ gắn kết người đọc cao hơn.", "people raising hands workshop", "civic engagement", "sự tham gia cộng đồng"),
                ],
            },
            {
                "topicId": "b2_health_psychology",
                "titleVi": "Tâm lý & Cân bằng tinh thần",
                "iconName": "psychology",
                "colorHex": "#0D9488",
                "words": [
                    w("mindfulness", "/ˈmaɪndflnəs/", "noun", "chánh niệm; sự chú tâm", "Five minutes of mindfulness calms pre-exam nerves.", "Năm phút thực hành chánh niệm giúp làm dịu lo âu trước kỳ thi.", "calm breathing lotus", "practice mindfulness", "thực hành chánh niệm"),
                    w("anxiety", "/æŋˈzaɪəti/", "noun", "sự lo âu", "Deep breathing gradually reduces speaking anxiety.", "Hít thở sâu dần làm giảm sự lo âu khi nói.", "calm hand over chest", "alleviate anxiety", "giảm bớt lo âu"),
                    w("cognitive", "/ˈkɒɡnətɪv/", "adjective", "thuộc nhận thức", "Bilingual reading improves long-term cognitive flexibility.", "Đọc song ngữ cải thiện sự linh hoạt nhận thức lâu dài.", "brain neural pathways", "cognitive flexibility", "linh hoạt nhận thức"),
                    w("well-being", "/ˌwel ˈbiːɪŋ/", "noun", "trạng thái an lành khỏe mạnh", "Adequate sleep is fundamental to emotional well-being.", "Ngủ đủ giấc là nền tảng cho sự khỏe mạnh tinh thần.", "morning sunlight park", "mental well-being", "sức khỏe tinh thần"),
                    w("fatigue", "/fəˈtiːɡ/", "noun", "sự mệt mỏi rã rời", "Screen breaks prevent eye strain and mental fatigue.", "Nghỉ giải lao khỏi màn hình giúp tránh mỏi mắt và mệt mỏi tinh thần.", "resting eyes sunlight", "combat fatigue", "chống lại mệt mỏi"),
                    w("empathy", "/ˈempəθi/", "noun", "sự thấu cảm", "Active listening demonstrates genuine empathy in conversation.", "Lắng nghe chủ động thể hiện sự thấu cảm chân thành khi trò chuyện.", "warm comforting tea", "show empathy", "thể hiện sự thấu cảm"),
                    w("self-discipline", "/ˌself ˈdɪsəplɪn/", "noun", "kỷ luật bản thân", "Self-discipline turns tiny daily sessions into real fluency.", "Kỷ luật bản thân biến những buổi học ngắn thành sự lưu loát.", "steady ticking clock", "build self-discipline", "rèn kỷ luật bản thân"),
                    w("cope", "/kəʊp/", "verb", "đối phó; vượt qua", "Structured checklists help students cope with heavy workloads.", "Danh sách việc rõ ràng giúp học sinh xoay xở với khối lượng học lớn.", "calm planner coffee", "cope with stress", "đối phó với căng thẳng"),
                    w("optimistic", "/ˌɒptɪˈmɪstɪk/", "adjective", "lạc quan", "An optimistic outlook helps you bounce back from mistakes.", "Thái độ lạc quan giúp bạn đứng dậy nhanh sau sai sót.", "bright sunrise hills", "stay optimistic", "giữ thái độ lạc quan"),
                    w("therapy", "/ˈθerəpi/", "noun", "liệu pháp trị liệu", "Music therapy can lower heart rate after intense study.", "Âm nhạc trị liệu giúp hạ nhịp tim sau giờ học căng thẳng.", "peaceful acoustic guitar", "speech therapy", "ngôn ngữ trị liệu"),
                    w("recharge", "/ˌriːˈtʃɑːdʒ/", "verb", "nạp lại năng lượng", "Weekend walks in green parks recharge my focus.", "Đi dạo cuối tuần trong công viên xanh giúp tôi nạp lại sự tập trung.", "walk in green forest", "recharge energy", "nạp lại năng lượng"),
                    w("trigger", "/ˈtrɪɡər/", "noun", "tác nhân kích hoạt", "Identify the triggers that cause late-night phone scrolling.", "Nhận diện tác nhân khiến bạn lướt điện thoại khuya.", "turning off phone alert", "stress trigger", "tác nhân gây căng thẳng"),
                    w("habitual", "/həˈbɪtʃuəl/", "adjective", "thuộc thói quen thường xuyên", "Habitual morning review cements new phrases effortlessly.", "Việc ôn tập theo thói quen mỗi sáng giúp khắc sâu cụm từ nhẹ nhàng.", "coffee and notebook", "habitual behavior", "hành vi theo thói quen"),
                    w("fulfilling", "/fʊlˈfɪlɪŋ/", "adjective", "mang lại cảm giác trọn vẹn", "Helping beginners speak their first sentences feels deeply fulfilling.", "Giúp người mới nói câu đầu tiên mang lại cảm giác rất trọn vẹn.", "smiling teacher student", "fulfilling experience", "trải nghiệm trọn vẹn"),
                    w("moderation", "/ˌmɒdəˈreɪʃn/", "noun", "sự điều độ", "Digital leisure works best when practiced in moderation.", "Giải trí số phát huy tốt nhất khi duy trì ở mức điều độ.", "balanced stone cairn", "in moderation", "một cách điều độ"),
                ],
            },
        ],
    },
    {
        "level": "C1",
        "titleVi": "Cao Cấp Học Thuật (C1)",
        "descriptionVi": "Từ vựng C1 sắc bén về chính sách, nghiên cứu phản biện, quản trị kinh tế và đạo đức.",
        "topics": [
            {
                "topicId": "c1_society_policy",
                "titleVi": "Society & Policy (Chính sách)",
                "iconName": "policy",
                "colorHex": "#7C3AED",
                "words": [
                    w("legislation", "/ˌledʒɪsˈleɪʃn/", "noun", "đạo luật; hệ thống pháp chế", "New privacy legislation protects citizens against unauthorized tracking.", "Đạo luật riêng tư mới bảo vệ công dân khỏi việc theo dõi trái phép.", "law gavel constitution", "enact legislation", "ban hành luật"),
                    w("implement", "/ˈɪmplɪment/", "verb", "thực thi; triển khai", "Municipalities struggled to implement the zoning reform smoothly.", "Chính quyền đô thị gặp khó khi triển khai cải cách quy hoạch.", "blueprint roadmap action", "implement a policy", "thực thi chính sách"),
                    w("inequality", "/ˌɪnɪˈkwɒləti/", "noun", "sự bất bình đẳng", "Targeted scholarships help narrow regional educational inequality.", "Học bổng đúng đối tượng giúp thu hẹp bất bình đẳng giáo dục vùng.", "uneven balance scale", "bridge inequality", "thu hẹp bất bình đẳng"),
                    w("infrastructure", "/ˈɪnfrəstrʌktʃər/", "noun", "cơ sở hạ tầng", "Reliable rail infrastructure connects suburban towns cleanly.", "Hạ tầng đường sắt tin cậy kết nối các đô thị vệ tinh gọn gàng.", "modern railway bridge", "public infrastructure", "hạ tầng công cộng"),
                    w("reform", "/rɪˈfɔːm/", "noun", "cuộc cải cách", "Curriculum reform prioritized critical reading over rote memorization.", "Cải cách chương trình ưu tiên đọc phản biện hơn học vẹt.", "architectural blueprint edit", "structural reform", "cải cách cơ cấu"),
                    w("subsidize", "/ˈsʌbsɪdaɪz/", "verb", "trợ cấp", "Cities often subsidize electric buses to cut commuter fares.", "Các thành phố thường trợ cấp xe buýt điện để giảm giá vé.", "electric city bus", "subsidize public transit", "trợ cấp giao thông công cộng"),
                    w("regulation", "/ˌreɡjuˈleɪʃn/", "noun", "quy định; sự điều tiết", "Strict labeling regulation ensures transparency in packaged foods.", "Quy định ghi nhãn nghiêm ngặt đảm bảo minh bạch thực phẩm đóng gói.", "compliance checklist seal", "strict regulation", "quy định nghiêm ngặt"),
                    w("disparity", "/dɪˈspærəti/", "noun", "sự chênh lệch rõ rệt", "The census highlighted a sharp income disparity across districts.", "Tổng điều tra chỉ ra sự chênh lệch thu nhập rõ rệt giữa các quận.", "bar chart comparison", "income disparity", "chênh lệch thu nhập"),
                    w("accountability", "/əˌkaʊntəˈbɪləti/", "noun", "trách nhiệm giải trình", "Open audits strengthen institutional accountability to taxpayers.", "Kiểm toán công khai củng cố trách nhiệm giải trình trước người nộp thuế.", "open ledger transparency", "public accountability", "trách nhiệm giải trình công"),
                    w("mandate", "/ˈmændeɪt/", "verb", "quy định bắt buộc; giao nhiệm vụ", "Safety codes mandate clear emergency exits on every floor.", "Quy chuẩn an toàn bắt buộc lối thoát hiểm rõ ràng ở mỗi tầng.", "official decree document", "mandate compliance", "bắt buộc tuân thủ"),
                    w("advocate", "/ˈædvəkeɪt/", "verb", "ủng hộ công khai; vận động", "Urban planners advocate wider shaded sidewalks for pedestrians.", "Nhà quy hoạch đô thị ủng hộ mở rộng vỉa hè có bóng cây cho người đi bộ.", "speaker podium civic", "advocate for reform", "vận động cải cách"),
                    w("demographic", "/ˌdeməˈɡræfɪk/", "adjective", "thuộc nhân khẩu học", "Demographic shifts are reshaping retirement savings systems.", "Biến đổi nhân khẩu học đang tái định hình hệ thống hưu trí.", "population pyramid chart", "demographic shift", "chuyển dịch nhân khẩu học"),
                    w("urbanization", "/ˌɜːbənaɪˈzeɪʃn/", "noun", "quá trình đô thị hóa", "Rapid urbanization places heavy demand on clean water supply.", "Đô thị hóa nhanh tạo áp lực lớn lên nguồn cấp nước sạch.", "skyline construction crane", "rapid urbanization", "đô thị hóa nhanh"),
                    w("jurisdiction", "/ˌdʒʊərɪsˈdɪkʃn/", "noun", "thẩm quyền pháp lý", "Data transfers fall under local data protection jurisdiction.", "Việc truyền dữ liệu thuộc thẩm quyền bảo vệ dữ liệu sở tại.", "courthouse pillars", "within jurisdiction", "trong phạm vi thẩm quyền"),
                    w("civic", "/ˈsɪvɪk/", "adjective", "thuộc công dân; đô thị", "Civic participation ensures neighborhood parks reflect local needs.", "Sự tham gia của công dân giúp công viên đáp ứng đúng nhu cầu địa phương.", "town hall community", "civic duty", "nghĩa vụ công dân"),
                ],
            },
            {
                "topicId": "c1_research_analysis",
                "titleVi": "Nghiên cứu & Phản biện",
                "iconName": "biotech",
                "colorHex": "#6D28D9",
                "words": [
                    w("empirical", "/ɪmˈpɪrɪkl/", "adjective", "dựa trên thực nghiệm", "Their argument rests on robust empirical observation rather than guesswork.", "Lập luận của họ dựa trên quan sát thực nghiệm vững chắc thay vì suy đoán.", "scientist microscope data", "empirical evidence", "bằng chứng thực nghiệm"),
                    w("corroborate", "/kəˈrɒbəreɪt/", "verb", "củng cố; xác thực thêm", "Independent soil samples corroborate the earlier climate findings.", "Các mẫu đất độc lập củng cố thêm phát hiện khí hậu trước đó.", "archival documents match", "corroborate findings", "xác thực kết quả nghiên cứu"),
                    w("methodology", "/ˌmeθəˈdɒlədʒi/", "noun", "phương pháp luận", "Replicating the study requires documenting your exact methodology.", "Tái lập nghiên cứu đòi hỏi ghi chép chính xác phương pháp luận.", "research process diagram", "research methodology", "phương pháp luận nghiên cứu"),
                    w("inference", "/ˈɪnfərəns/", "noun", "suy luận logic", "Distinguish direct observation from statistical inference.", "Phân biệt rõ quan sát trực tiếp với suy luận thống kê.", "detective clue board", "draw an inference", "rút ra suy luận"),
                    w("ambiguity", "/ˌæmbɪˈɡjuːəti/", "noun", "tính mơ hồ; đa nghĩa", "Define key variables early to eliminate conceptual ambiguity.", "Định nghĩa biến số sớm để loại bỏ sự mơ hồ khái niệm.", "foggy crossroads sign", "eliminate ambiguity", "loại bỏ sự mơ hồ"),
                    w("scrutinize", "/ˈskruːtənaɪz/", "verb", "xem xét kỹ lưỡng; soi xét", "Peer reviewers scrutinize sample size and error margins.", "Người phản biện xem xét kỹ cỡ mẫu và biên độ sai số.", "magnifying lens paper", "scrutinize closely", "soi xét kỹ lưỡng"),
                    w("plausible", "/ˈplɔːzəbl/", "adjective", "hợp lý; có vẻ đáng tin", "They proposed a plausible explanation for the unexpected drop.", "Họ đưa ra lời giải thích hợp lý cho sự sụt giảm bất ngờ.", "puzzle pieces logical", "plausible explanation", "lời giải thích hợp lý"),
                    w("discrepancy", "/dɪˈskrepənsi/", "noun", "sự sai lệch; mâu thuẫn số liệu", "The audit uncovered a tiny discrepancy between the two ledgers.", "Đợt kiểm toán phát hiện sai lệch nhỏ giữa hai sổ cái.", "two differing charts", "minor discrepancy", "sai lệch nhỏ"),
                    w("synthesize", "/ˈsɪnθəsaɪz/", "verb", "tổng hợp kết nối", "Good literature reviews synthesize findings across decades.", "Tổng quan tài liệu tốt tổng hợp phát hiện qua nhiều thập kỷ.", "merging streams diagram", "synthesize information", "tổng hợp thông tin"),
                    w("refute", "/rɪˈfjuːt/", "verb", "bác bỏ", "Longitudinal data helped refute the outdated nutrition myth.", "Dữ liệu theo dõi dài hạn giúp bác bỏ quan niệm dinh dưỡng lỗi thời.", "cross out myth chart", "refute an argument", "bác bỏ một lập luận"),
                    w("correlation", "/ˌkɒrəˈleɪʃn/", "noun", "mối tương quan", "Remember that statistical correlation does not automatically prove causation.", "Hãy nhớ rằng tương quan thống kê không tự động chứng minh nhân quả.", "scatter plot graph", "positive correlation", "tương quan thuận"),
                    w("rigorous", "/ˈrɪɡərəs/", "adjective", "khắt khe; chặt chẽ nghiêm ngặt", "Medicine trials undergo rigorous safety evaluation before approval.", "Thử nghiệm thuốc trải qua đánh giá an toàn nghiêm ngặt trước khi duyệt.", "strict quality lab", "rigorous testing", "kiểm định nghiêm ngặt"),
                    w("variable", "/ˈveəriəbl/", "noun", "biến số", "Isolating a single variable clarifies cause and effect.", "Cô lập một biến số duy nhất giúp làm rõ quan hệ nhân quả.", "math equation sliders", "confounding variable", "biến gây nhiễu"),
                    w("paradigm", "/ˈpærədaɪm/", "noun", "hệ hình tư duy; khuôn mẫu", "Spaced retrieval created a new paradigm in vocabulary instruction.", "Gợi nhớ giãn cách tạo ra hệ hình mới trong dạy từ vựng.", "shifting prism light", "paradigm shift", "chuyển dịch hệ hình"),
                    w("substantiate", "/səbˈstænʃieɪt/", "verb", "chứng minh có cơ sở", "Please substantiate your claim with two peer-reviewed citations.", "Hãy chứng minh nhận định của bạn bằng hai trích dẫn phản biện.", "stamped citation folder", "substantiate a claim", "chứng minh một tuyên bố"),
                ],
            },
            {
                "topicId": "c1_economics_governance",
                "titleVi": "Kinh tế & Quản trị vĩ mô",
                "iconName": "account_balance",
                "colorHex": "#4338CA",
                "words": [
                    w("inflation", "/ɪnˈfleɪʃn/", "noun", "lạm phát", "Moderate monetary policy aims to keep inflation predictable.", "Chính sách tiền tệ ôn hòa nhằm giữ lạm phát ở mức dự báo được.", "rising price tag graph", "curb inflation", "kiềm chế lạm phát"),
                    w("fiscal", "/ˈfɪskl/", "adjective", "thuộc tài khóa; ngân sách công", "Prudent fiscal planning protects reserves during downturns.", "Hoạch định tài khóa thận trọng bảo vệ dự trữ khi suy thoái.", "government treasury building", "fiscal policy", "chính sách tài khóa"),
                    w("deficit", "/ˈdefɪsɪt/", "noun", "thâm hụt", "Higher export revenue helped narrow the annual trade deficit.", "Doanh thu xuất khẩu tăng giúp thu hẹp thâm hụt thương mại hằng năm.", "red minus budget chart", "budget deficit", "thâm hụt ngân sách"),
                    w("allocation", "/ˌæləˈkeɪʃn/", "noun", "sự phân bổ nguồn lực", "Transparent resource allocation builds confidence across teams.", "Phân bổ nguồn lực minh bạch tạo niềm tin cho các đội ngũ.", "pie chart segments", "resource allocation", "phân bổ nguồn lực"),
                    w("sustainable growth", "/səˈsteɪnəbl ɡrəʊθ/", "noun", "tăng trưởng bền vững", "Clean energy investments drive long-term sustainable growth.", "Đầu tư năng lượng sạch thúc đẩy tăng trưởng bền vững dài hạn.", "green sprout chart", "promote sustainable growth", "thúc đẩy tăng trưởng bền vững"),
                    w("incentivize", "/ɪnˈsentɪvaɪz/", "verb", "khuyến khích bằng cơ chế", "Tax credits incentivize factories to upgrade clean filters.", "Ưu đãi thuế khuyến khích nhà máy nâng cấp bộ lọc sạch.", "solar factory upgrade", "incentivize innovation", "khuyến khích đổi mới"),
                    w("volatility", "/ˌvɒləˈtɪləti/", "noun", "tính biến động thất thường", "Diversified portfolios weather currency volatility far better.", "Danh mục đa dạng chống chịu biến động tiền tệ tốt hơn nhiều.", "fluctuating stock wave", "market volatility", "biến động thị trường"),
                    w("monopoly", "/məˈnɒpəli/", "noun", "sự độc quyền", "Fair competition rules prevent a single firm holding a monopoly.", "Luật cạnh tranh công bằng ngăn một doanh nghiệp nắm độc quyền.", "chess king single board", "hold a monopoly", "nắm giữ độc quyền"),
                    w("recession", "/rɪˈseʃn/", "noun", "suy thoái kinh tế", "Small exporters diversified early ahead of the mild recession.", "Nhà xuất khẩu nhỏ đa dạng hóa sớm trước đợt suy thoái nhẹ.", "downward market graph", "economic recession", "suy thoái kinh tế"),
                    w("audit", "/ˈɔːdɪt/", "noun", "cuộc kiểm toán", "An independent audit verified all municipal project expenses.", "Kiểm toán độc lập xác minh toàn bộ chi phí dự án đô thị.", "accountant calculator ledger", "independent audit", "kiểm toán độc lập"),
                    w("viable", "/ˈvaɪəbl/", "adjective", "khả thi; đủ sức tồn tại", "Community cooperatives offer a viable model for rural growers.", "Hợp tác xã cộng đồng mang lại mô hình khả thi cho nông dân.", "healthy green sapling", "economically viable", "khả thi về kinh tế"),
                    w("procurement", "/prəˈkjʊəmənt/", "noun", "hoạt động thu mua; đấu thầu", "Digital procurement portals reduce delays and paperwork.", "Cổng mua sắm số hóa giúp giảm chậm trễ và thủ tục giấy tờ.", "supply contract signing", "public procurement", "mua sắm công"),
                    w("equilibrium", "/ˌiːkwɪˈlɪbriəm/", "noun", "trạng thái cân bằng", "Supply and demand gradually reached a stable price equilibrium.", "Cung và cầu dần đạt đến trạng thái cân bằng giá ổn định.", "balanced brass scale", "market equilibrium", "cân bằng thị trường"),
                    w("leverage", "/ˈlevərɪdʒ/", "verb", "tận dụng làm đòn bẩy", "Local startups leverage open datasets to train specialized tools.", "Startup địa phương tận dụng dữ liệu mở để huấn luyện công cụ chuyên biệt.", "lever lifting stone", "leverage strengths", "tận dụng thế mạnh"),
                    w("dividend", "/ˈdɪvɪdend/", "noun", "cổ tức; lợi ích thu được", "Early literacy programs pay a lifelong social dividend.", "Chương trình đọc viết sớm mang lại lợi ích xã hội trọn đời.", "growth harvest coins", "pay dividends", "mang lại trái ngọt"),
                ],
            },
            {
                "topicId": "c1_culture_ethics",
                "titleVi": "Văn hóa & Đạo đức học thuật",
                "iconName": "balance",
                "colorHex": "#9333EA",
                "words": [
                    w("integrity", "/ɪnˈteɡrəti/", "noun", "sự liêm chính; chính trực", "Academic integrity requires citing every external source honestly.", "Liêm chính học thuật đòi hỏi trích dẫn trung thực mọi nguồn tham khảo.", "marble pillar upright", "academic integrity", "liêm chính học thuật"),
                    w("plagiarism", "/ˈpleɪdʒərɪzəm/", "noun", "hành vi đạo văn", "Proper paraphrasing and quotation keep essays free from plagiarism.", "Diễn giải lại và trích dẫn đúng cách giúp bài luận tránh đạo văn.", "book citation marks", "avoid plagiarism", "tránh đạo văn"),
                    w("ethical", "/ˈeθɪkl/", "adjective", "thuộc đạo đức; chuẩn mực", "Researchers obtained ethical clearance before interviewing participants.", "Nhà nghiên cứu xin chấp thuận đạo đức trước khi phỏng vấn người tham gia.", "compass ethical choice", "ethical dilemma", "tình thế lưỡng nan đạo đức"),
                    w("heritage", "/ˈherɪtɪdʒ/", "noun", "di sản văn hóa", "Preserving folk songs protects intangible cultural heritage.", "Lưu giữ dân ca góp phần bảo vệ di sản văn hóa phi vật thể.", "ancient wooden temple", "cultural heritage", "di sản văn hóa"),
                    w("authentic", "/ɔːˈθentɪk/", "adjective", "nguyên bản; chân thực", "Listening to authentic podcasts exposes learners to natural rhythm.", "Nghe podcast nguyên bản giúp người học tiếp xúc nhịp điệu tự nhiên.", "artisan handmade pottery", "authentic experience", "trải nghiệm chân thực"),
                    w("assimilation", "/əˌsɪmɪˈleɪʃn/", "noun", "sự đồng hóa; tiếp thu hòa nhập", "Healthy cultural exchange favors integration over forced assimilation.", "Giao lưu văn hóa lành mạnh đề cao hội nhập hơn đồng hóa cưỡng ép.", "woven colorful fabric", "cultural assimilation", "đồng hóa văn hóa"),
                    w("dignity", "/ˈdɪɡnəti/", "noun", "phẩm giá; lòng tự trọng", "Respectful dialogue preserves the dignity of every speaker.", "Đối thoại tôn trọng giữ gìn phẩm giá cho mọi người nói.", "respectful bow greeting", "human dignity", "phẩm giá con người"),
                    w("consent", "/kənˈsent/", "noun", "sự đồng thuận; ưng thuận", "Medical apps must ask explicit consent before recording audio.", "Ứng dụng y tế phải xin đồng thuận rõ ràng trước khi ghi âm.", "signed consent checkbox", "informed consent", "đồng thuận có hiểu biết"),
                    w("compulsory", "/kəmˈpʌlsəri/", "adjective", "mang tính bắt buộc", "Ethics workshops are compulsory for all incoming researchers.", "Hội thảo đạo đức là bắt buộc đối với mọi nghiên cứu sinh mới.", "stamped rule book", "compulsory course", "môn học bắt buộc"),
                    w("altruism", "/ˈæltruɪzəm/", "noun", "lòng vị tha", "Quiet neighborhood mutual aid reflects everyday altruism.", "Sự tương trợ âm thầm trong khu phố phản ánh lòng vị tha thường ngày.", "hands sharing bread", "act of altruism", "hành động vị tha"),
                    w("prejudice", "/ˈpredʒudɪs/", "noun", "thành kiến", "Cross-cultural dialogue helps dissolve unfounded social prejudice.", "Đối thoại liên văn hóa giúp xóa tan thành kiến xã hội vô căn cứ.", "open window light", "overcome prejudice", "vượt qua thành kiến"),
                    w("indigenous", "/ɪnˈdɪdʒɪnəs/", "adjective", "bản địa", "Botanists worked alongside indigenous elders to catalog rare herbs.", "Nhà thực vật học hợp tác cùng người lớn tuổi bản địa lập danh mục thảo dược quý.", "traditional mountain village", "indigenous knowledge", "tri thức bản địa"),
                    w("preserve", "/prɪˈzɜːv/", "verb", "bảo tồn; gìn giữ", "Digital archives preserve fragile manuscripts for future scholars.", "Kho lưu trữ số bảo tồn bản thảo mong manh cho học giả tương lai.", "museum glass archive", "preserve heritage", "bảo tồn di sản"),
                    w("autonomous", "/ɔːˈtɒnəməs/", "adjective", "tự chủ; độc lập", "Autonomous learners choose reading topics that match their curiosity.", "Người học tự chủ chọn chủ đề đọc hợp với sự tò mò của mình.", "sailboat open sea", "autonomous learner", "người học tự chủ"),
                    w("discourse", "/ˈdɪskɔːs/", "noun", "diễn ngôn; cuộc bàn luận chuyên sâu", "Thoughtful essays elevate public discourse beyond slogans.", "Những bài luận sâu sắc nâng tầm diễn ngôn công chúng vượt khỏi khẩu hiệu.", "academic forum table", "public discourse", "diễn ngôn công chúng"),
                ],
            },
        ],
    },
    {
        "level": "C2",
        "titleVi": "Tinh Thông Ngôn Ngữ (C2)",
        "descriptionVi": "Từ vựng C2 tinh tế về hùng biện, triết học nhận thức và sắc thái văn phong.",
        "topics": [
            {
                "topicId": "c2_nuance_rhetoric",
                "titleVi": "Nuance & Rhetoric (Hùng biện)",
                "iconName": "record_voice_over",
                "colorHex": "#581C87",
                "words": [
                    w("eloquent", "/ˈeləkwənt/", "adjective", "hùng hồn; giàu sức biểu cảm", "Her eloquent closing remark moved the entire auditorium.", "Lời kết đầy hùng hồn của cô đã lay động cả hội trường.", "spotlight stage speaker", "eloquent speech", "bài diễn thuyết hùng hồn"),
                    w("equivocal", "/ɪˈkwɪvəkl/", "adjective", "lập lờ; nước đôi", "Critics dismissed the spokesperson's equivocal reply as evasive.", "Giới phê bình cho rằng câu trả lời nước đôi của người phát ngôn là né tránh.", "forking misty path", "equivocal statement", "phát ngôn nước đôi"),
                    w("nuance", "/ˈnjuːɑːns/", "noun", "sắc thái tinh tế", "Mastering synonyms lets you convey every emotional nuance.", "Làm chủ từ đồng nghĩa giúp bạn truyền tải mọi sắc thái cảm xúc.", "painter color palette", "subtle nuance", "sắc thái tinh tế"),
                    w("cogent", "/ˈkəʊdʒənt/", "adjective", "vững chắc; đầy sức thuyết phục", "She delivered a cogent rebuttal backed by clear statistics.", "Cô ấy đưa ra lập luận phản bác sắc bén kèm số liệu rõ ràng.", "chess checkmate board", "cogent argument", "lập luận đanh thép"),
                    w("verbose", "/vɜːˈbəʊs/", "adjective", "dài dòng; rườm rà chữ nghĩa", "Trim verbose introductions so your thesis lands immediately.", "Cắt gọn phần mở bài dài dòng để luận điểm đi thẳng vào trọng tâm.", "red pen editing text", "verbose style", "lối viết dài dòng"),
                    w("succinct", "/səkˈsɪŋkt/", "adjective", "súc tích; cô đọng", "A succinct two-line summary respects busy readers.", "Bản tóm tắt hai dòng súc tích tôn trọng thời gian của người đọc bận rộn.", "minimalist note card", "succinct summary", "tóm tắt súc tích"),
                    w("rhetoric", "/ˈretərɪk/", "noun", "nghệ thuật tu từ; lời lẽ hoa mỹ", "Look beneath dramatic rhetoric to check actual policy details.", "Hãy nhìn sâu sau lớp ngôn từ hoa mỹ để kiểm tra chi tiết chính sách.", "classical amphitheater", "empty rhetoric", "lời lẽ sáo rỗng"),
                    w("concede", "/kənˈsiːd/", "verb", "thừa nhận; nhượng bộ một phần", "Strong essays concede minor counterpoints before refuting them.", "Bài luận hay thừa nhận điểm phản biện nhỏ trước khi bác bỏ chúng.", "graceful chess handshake", "concede a point", "thừa nhận một luận điểm"),
                    w("disseminate", "/dɪˈsemɪneɪt/", "verb", "phổ biến rộng rãi", "Open journals disseminate vital medical findings rapidly.", "Tạp chí mở phổ biến nhanh chóng các phát hiện y khoa thiết yếu.", "dandelion seeds wind", "disseminate knowledge", "phổ biến tri thức"),
                    w("understate", "/ˌʌndəˈsteɪt/", "verb", "nói giảm; đánh giá chưa hết", "Official briefs often understate the logistical hurdles ahead.", "Báo cáo chính thức thường nói giảm những trở ngại hậu cần phía trước.", "iceberg beneath surface", "understate the impact", "nói giảm tác động"),
                    w("implication", "/ˌɪmplɪˈkeɪʃn/", "noun", "hàm ý; hệ lụy sâu xa", "Consider the ethical implications of automated hiring filters.", "Hãy cân nhắc các hệ lụy đạo đức của bộ lọc tuyển dụng tự động.", "domino chain reaction", "far-reaching implications", "hệ lụy sâu rộng"),
                    w("rebuttal", "/rɪˈbʌtl/", "noun", "lời bác bỏ phản chứng", "Prepare a calm rebuttal grounded in verified records.", "Chuẩn bị lời phản bác điềm tĩnh dựa trên hồ sơ đã xác minh.", "debate notes podium", "calm rebuttal", "phản bác điềm tĩnh"),
                    w("persuasive", "/pəˈsweɪsɪv/", "adjective", "giàu sức thuyết phục", "Concrete stories make abstract statistics far more persuasive.", "Câu chuyện cụ thể khiến số liệu trừu tượng thuyết phục hơn nhiều.", "engaged listeners table", "persuasive evidence", "bằng chứng thuyết phục"),
                    w("unambiguous", "/ˌʌnæmˈbɪɡjuəs/", "adjective", "rõ ràng minh bạch; không thể hiểu nhầm", "Write unambiguous instructions for laboratory safety checks.", "Viết hướng dẫn rõ ràng không mơ hồ cho kiểm tra an toàn phòng thí nghiệm.", "bright clear signpost", "unambiguous terms", "điều khoản rõ ràng"),
                    w("ironic", "/aɪˈrɒnɪk/", "adjective", "trớ trêu; mỉa mai", "It is ironic that a time-saving app consumes an hour to configure.", "Thật trớ trêu khi ứng dụng tiết kiệm thời gian lại mất cả giờ cấu hình.", "comedic theater mask", "deeply ironic", "hết sức trớ trêu"),
                ],
            },
            {
                "topicId": "c2_philosophy_cognition",
                "titleVi": "Triết học & Nhận thức sâu",
                "iconName": "psychology",
                "colorHex": "#6B21A8",
                "words": [
                    w("ephemeral", "/ɪˈfemərəl/", "adjective", "phù du; chóng tàn", "Social media trends are remarkably ephemeral compared to classic prose.", "Xu hướng mạng xã hội chóng tàn hơn rất nhiều so với văn chương kinh điển.", "cherry blossoms breeze", "ephemeral nature", "bản chất phù du"),
                    w("ubiquitous", "/juːˈbɪkwɪtəs/", "adjective", "có mặt khắp mọi nơi", "Cloud storage has become nearly ubiquitous in modern workflows.", "Lưu trữ đám mây gần như hiện diện khắp nơi trong quy trình hiện đại.", "city lights night", "become ubiquitous", "trở nên phổ biến khắp nơi"),
                    w("dichotomy", "/daɪˈkɒtəmi/", "noun", "sự phân đôi đối lập", "Good teachers avoid a false dichotomy between speed and accuracy.", "Giáo viên giỏi tránh sự đối lập giả tạo giữa tốc độ và độ chính xác.", "ying yang split stone", "false dichotomy", "sự phân đôi sai lầm"),
                    w("pragmatic", "/præɡˈmætɪk/", "adjective", "thực dụng; thiết thực", "Adopt a pragmatic study plan tailored to busy workdays.", "Áp dụng kế hoạch học thiết thực vừa vặn với ngày làm việc bận rộn.", "simple compass map", "pragmatic approach", "cách tiếp cận thực tế"),
                    w("ambivalent", "/æmˈbɪvələnt/", "adjective", "mâu thuẫn nội tâm; lưỡng lự", "Many workers feel ambivalent about always-on messaging tools.", "Nhiều nhân viên có cảm xúc lẫn lộn với công cụ nhắn tin trực tuyến 24/7.", "person looking two ways", "feel ambivalent", "cảm thấy lưỡng lự"),
                    w("introspection", "/ˌɪntrəˈspekʃn/", "noun", "sự tự vấn nội tâm", "Quiet evening journaling encourages honest introspection.", "Viết nhật ký buổi tối yên tĩnh khuyến khích sự tự soi chiếu chân thành.", "still lake reflection", "quiet introspection", "suy tư nội tâm"),
                    w("intrinsic", "/ɪnˈtrɪnzɪk/", "adjective", "nội tại; thuộc bản chất bên trong", "Curiosity sparks stronger intrinsic motivation than badges alone.", "Sự tò mò khơi nguồn động lực nội tại mạnh hơn huy hiệu đơn thuần.", "glowing crystal core", "intrinsic motivation", "động lực nội tại"),
                    w("juxtapose", "/ˌdʒʌkstəˈpəʊz/", "verb", "đặt cạnh nhau để đối chiếu", "The exhibit juxtaposes hand-drawn maps with satellite imagery.", "Triển lãm đặt bản đồ vẽ tay cạnh ảnh vệ tinh để đối chiếu.", "vintage map beside tablet", "juxtapose ideas", "đặt đối chiếu ý tưởng"),
                    w("paradox", "/ˈpærədɒks/", "noun", "nghịch lý", "Choice overload creates a paradox where buyers leave empty-handed.", "Quá tải lựa chọn tạo nghịch lý khiến người mua rời đi tay không.", "infinite staircase illusion", "apparent paradox", "nghịch lý bề ngoài"),
                    w("transient", "/ˈtrænziənt/", "adjective", "thoáng qua; tạm thời", "Transient enthusiasm fades unless anchored in daily routine.", "Hứng thú nhất thời sẽ phai nhạt nếu không neo vào thói quen hằng ngày.", "passing morning mist", "transient phase", "giai đoạn thoáng qua"),
                    w("synthesize", "/ˈsɪnθəsaɪz/", "verb", "dung hợp; kết tinh", "Cross-disciplinary thinkers synthesize ideas from science and art.", "Người tư duy liên ngành dung hợp ý tưởng từ khoa học và nghệ thuật.", "prism combining light", "synthesize perspectives", "dung hợp các góc nhìn"),
                    w("heuristic", "/hjuəˈrɪstɪk/", "noun", "phương pháp kinh nghiệm rút gọn", "Educated guessing is a fast heuristic when decoding unfamiliar roots.", "Đoán có cơ sở là mẹo kinh nghiệm nhanh khi giải mã gốc từ lạ.", "maze shortcut trail", "mental heuristic", "lối tắt tư duy"),
                    w("postulate", "/ˈpɒstjʊleɪt/", "verb", "đặt định đề; giả định nền tảng", "Economists postulate rational choice, though emotion often steers buyers.", "Nhà kinh tế giả định lựa chọn lý trí dù cảm xúc thường dẫn dắt người mua.", "geometry compass diagram", "postulate a theory", "đề xuất lý thuyết"),
                    w("tenacious", "/təˈneɪʃəs/", "adjective", "bền bỉ; ngoan cường", "Tenacious learners revisit difficult idioms until they click.", "Người học bền bỉ ôn lại thành ngữ khó cho đến khi thấm nhuần.", "root gripping cliff", "tenacious effort", "nỗ lực bền bỉ"),
                    w("axiom", "/ˈæksiəm/", "noun", "tiên đề; chân lý hiển nhiên", "Clear feedback loops are a core axiom of deliberate practice.", "Vòng phản hồi rõ ràng là tiên đề cốt lõi của việc luyện tập có chủ đích.", "engraved stone maxim", "fundamental axiom", "tiên đề nền tảng"),
                ],
            },
            {
                "topicId": "c2_literary_precision",
                "titleVi": "Diễn đạt Tinh tế & Văn phong",
                "iconName": "auto_stories",
                "colorHex": "#4C1D95",
                "words": [
                    w("articulate", "/ɑːˈtɪkjʊleɪt/", "verb", "diễn đạt gãy gọn rõ ràng", "Take a breath to articulate complex thoughts clearly.", "Hít thở một nhịp để diễn đạt rành mạch những suy nghĩ phức tạp.", "fountain pen notebook", "articulate clearly", "diễn đạt gãy gọn"),
                    w("discerning", "/dɪˈsɜːnɪŋ/", "adjective", "sắc sảo; tinh tường", "Discerning readers notice subtle shifts in narrator tone.", "Độc giả tinh tường nhận ra chuyển biến tinh tế trong giọng kể.", "tea taster porcelain cup", "discerning reader", "độc giả tinh tường"),
                    w("fastidious", "/fæˈstɪdiəs/", "adjective", "cầu toàn tỉ mỉ", "Fastidious editors polish every punctuation mark before print.", "Biên tập viên tỉ mỉ trau chuốt từng dấu câu trước khi in.", "calligraphy brush desk", "fastidious attention", "sự tỉ mỉ kỹ lưỡng"),
                    w("candid", "/ˈkændɪd/", "adjective", "thẳng thắn; bộc trực chân thành", "A candid review highlights both strengths and blind spots.", "Đánh giá thẳng thắn chỉ rõ cả điểm mạnh lẫn điểm mù.", "open honest conversation", "candid reflection", "chia sẻ thẳng thắn"),
                    w("resonate", "/ˈrezəneɪt/", "verb", "cộng hưởng; chạm tới cảm xúc", "Stories of small daily wins resonate with self-learners.", "Câu chuyện về chiến thắng nhỏ mỗi ngày chạm tới trái tim người tự học.", "acoustic violin strings", "resonate deeply", "cộng hưởng sâu sắc"),
                    w("lucid", "/ˈluːsɪd/", "adjective", "sáng sủa; mạch lạc dễ hiểu", "Her lucid explanation untangled a notoriously dense chapter.", "Lời giảng mạch lạc của cô tháo gỡ cả một chương sách khó nhằn.", "clear mountain stream", "lucid prose", "văn phong sáng rõ"),
                    w("conjecture", "/kənˈdʒektʃər/", "noun", "sự phỏng đoán chưa kiểm chứng", "Stick to documented evidence rather than idle conjecture.", "Hãy bám sát bằng chứng lưu trữ thay vì suy đoán vu vơ.", "magnifying glass puzzle", "pure conjecture", "phỏng đoán thuần túy"),
                    w("meticulous", "/məˈtɪkjələs/", "adjective", "tỉ mỉ; kỹ lưỡng từng chi tiết", "Meticulous proofreading prevents embarrassing typos in contracts.", "Soát lỗi tỉ mỉ giúp tránh sai sót chính tả đáng tiếc trong hợp đồng.", "watchmaker tiny gears", "meticulous care", "sự chăm chút tỉ mỉ"),
                    w("proliferate", "/prəˈlɪfəreɪt/", "verb", "sinh sôi nảy nở nhanh chóng", "Language exchange groups continue to proliferate across university campuses.", "Các nhóm trao đổi ngôn ngữ tiếp tục nở rộ khắp khuôn viên đại học.", "blooming spring garden", "proliferate rapidly", "lan rộng nhanh chóng"),
                    w("immutable", "/ɪˈmjuːtəbl/", "adjective", "bất biến; không thể lay chuyển", "Pronunciation rules feel immutable until you explore regional accents.", "Quy tắc phát âm tưởng như bất biến cho tới khi bạn khám phá giọng vùng miền.", "carved granite monument", "immutable law", "quy luật bất biến"),
                    w("exemplify", "/ɪɡˈzemplɪfaɪ/", "verb", "là ví dụ tiêu biểu minh họa", "Short proverbs exemplify how rhythm aids human memory.", "Tục ngữ ngắn minh họa tiêu biểu cách nhịp điệu hỗ trợ trí nhớ.", "illuminated open book", "exemplify a trend", "tiêu biểu cho xu hướng"),
                    w("ambiguous", "/æmˈbɪɡjuəs/", "adjective", "mơ hồ nhiều cách hiểu", "Avoid ambiguous pronouns when referring to two different subjects.", "Tránh dùng đại từ mơ hồ khi nhắc tới hai chủ ngữ khác nhau.", "crossed blurry arrows", "ambiguous phrasing", "cách diễn đạt mơ hồ"),
                    w("quintessential", "/ˌkwɪntɪˈsenʃl/", "adjective", "tinh túy; điển hình nhất", "Afternoon tea remains a quintessential British social ritual.", "Trà chiều vẫn là nghi thức giao tiếp điển hình tinh túy của Anh.", "classic porcelain tea set", "quintessential example", "ví dụ điển hình nhất"),
                    w("undermine", "/ˌʌndəˈmaɪn/", "verb", "làm xói mòn; suy yếu ngầm", "Inconsistent sleep habits quietly undermine vocabulary retention.", "Thói quen ngủ thất thường âm thầm làm suy giảm khả năng ghi nhớ từ vựng.", "waves eroding sand", "undermine confidence", "làm suy giảm sự tự tin"),
                    w("concise", "/kənˈsaɪs/", "adjective", "ngắn gọn mà đủ ý", "Keep slide bullet points concise so listeners stay engaged.", "Giữ gạch đầu dòng trên slide ngắn gọn để người nghe luôn tập trung.", "clean minimal notes", "concise phrasing", "cách diễn đạt gọn gàng"),
                ],
            },
        ],
    },
]

IELTS_PACK = {
    "level": "IELTS",
    "titleVi": "Luyện thi IELTS Academic",
    "descriptionVi": "Từ vựng và collocation học thuật trọng tâm cho IELTS Reading, Listening, Writing và Speaking.",
    "topics": [
        {
            "topicId": "ielts_environment_sustainability",
            "titleVi": "IELTS: Environment & Sustainability",
            "iconName": "eco",
            "colorHex": "#059669",
            "words": [
                w("biodiversity", "/ˌbaɪəʊdaɪˈvɜːsəti/", "noun", "đa dạng sinh học", "Wetland sanctuaries safeguard fragile coastal biodiversity.", "Khu bảo tồn đất ngập nước bảo vệ đa dạng sinh học ven biển mong manh.", "rainforest ecosystem birds", "protect biodiversity", "bảo vệ đa dạng sinh học"),
                w("deforestation", "/ˌdiːˌfɒrɪˈsteɪʃn/", "noun", "nạn phá rừng", "Satellite alerts help rangers curb illegal deforestation rapidly.", "Cảnh báo vệ tinh giúp kiểm lâm ngăn chặn nạn phá rừng trái phép nhanh chóng.", "forest canopy preservation", "combat deforestation", "chống nạn phá rừng"),
                w("renewable", "/rɪˈnjuːəbl/", "adjective", "có thể tái tạo", "Offshore wind turbines supply clean renewable electricity to coastal cities.", "Tua-bin gió ngoài khơi cung cấp điện tái tạo sạch cho thành phố ven biển.", "offshore wind turbines", "renewable energy sources", "nguồn năng lượng tái tạo"),
                w("emissions", "/ɪˈmɪʃnz/", "noun", "khí thải", "Electrifying delivery vans cuts urban carbon emissions noticeably.", "Điện khí hóa xe tải giao hàng giảm đáng kể lượng khí thải carbon đô thị.", "clean electric city transit", "curb carbon emissions", "cắt giảm khí thải carbon"),
                w("ecosystem", "/ˈiːkəʊsɪstəm/", "noun", "hệ sinh thái", "Coral reefs form a delicate marine ecosystem supporting thousands of species.", "Rạn san hô tạo thành hệ sinh thái biển mong manh nuôi sống hàng ngàn loài.", "coral reef marine life", "delicate ecosystem", "hệ sinh thái mong manh"),
                w("mitigate", "/ˈmɪtɪɡeɪt/", "verb", "giảm nhẹ; làm dịu tác hại", "Urban tree canopies mitigate extreme summer heatwaves effectively.", "Tán cây đô thị giúp giảm nhẹ hiệu quả các đợt nắng nóng cực đoan mùa hè.", "green street canopy trees", "mitigate climate impacts", "giảm nhẹ tác động khí hậu"),
                w("conservation", "/ˌkɒnsəˈveɪʃn/", "noun", "sự bảo tồn", "Marine conservation zones allow depleted fish stocks to recover.", "Khu bảo tồn biển cho phép nguồn cá suy kiệt phục hồi.", "ocean marine sanctuary", "wildlife conservation", "bảo tồn động vật hoang dã"),
                w("contaminate", "/kənˈtæmɪneɪt/", "verb", "làm ô nhiễm; nhiễm bẩn", "Industrial runoff must never contaminate local groundwater wells.", "Nước thải công nghiệp tuyệt đối không được làm nhiễm bẩn giếng nước ngầm.", "clean water testing lab", "contaminate waterways", "làm ô nhiễm nguồn nước"),
                w("deplete", "/dɪˈpliːt/", "verb", "làm cạn kiệt", "Over-pumping can rapidly deplete underground aquifers during droughts.", "Bơm quá mức có thể nhanh chóng làm cạn kiệt tầng chứa nước ngầm mùa hạn.", "dry riverbed water conservation", "deplete natural resources", "làm cạn kiệt tài nguyên thiên nhiên"),
                w("ecological", "/ˌiːkəˈlɒdʒɪkl/", "adjective", "thuộc sinh thái", "Lowering packaging waste shrinks every household's ecological footprint.", "Giảm rác bao bì giúp thu nhỏ dấu chân sinh thái của mỗi hộ gia đình.", "green leaf footprint", "ecological footprint", "dấu chân sinh thái"),
                w("biodegradable", "/ˌbaɪəʊdɪˈɡreɪdəbl/", "adjective", "phân hủy sinh học", "Cafes switched from foam cups to biodegradable plant-fiber containers.", "Quán cà phê chuyển từ ly xốp sang hộp sợi thực vật phân hủy sinh học.", "compostable bamboo tableware", "biodegradable packaging", "bao bì phân hủy sinh học"),
                w("sustainability", "/səˌsteɪnəˈbɪləti/", "noun", "tính bền vững", "Long-term urban sustainability requires cleaner transit and greener roofs.", "Tính bền vững đô thị dài hạn đòi hỏi giao thông sạch và mái nhà phủ xanh.", "rooftop green garden city", "environmental sustainability", "bền vững môi trường"),
                w("habitat", "/ˈhæbɪtæt/", "noun", "môi trường sống tự nhiên", "Highway wildlife bridges reconnect fragmented forest habitats.", "Cầu vượt sinh thái trên cao tốc nối lại các môi trường sống rừng bị chia cắt.", "wildlife overpass forest", "natural habitat loss", "mất môi trường sống tự nhiên"),
                w("fossil fuel", "/ˈfɒsl fjuːəl/", "noun", "nhiên liệu hóa thạch", "Subsidizing solar grids reduces dependence on imported fossil fuel.", "Trợ giá điện mặt trời giúp giảm sự phụ thuộc vào nhiên liệu hóa thạch nhập khẩu.", "solar panel array hills", "phase out fossil fuels", "loại bỏ dần nhiên liệu hóa thạch"),
                w("resilience", "/rɪˈzɪliəns/", "noun", "khả năng chống chịu phục hồi", "Coastal mangroves boost shoreline resilience against seasonal typhoons.", "Rừng ngập mặn tăng khả năng chống chịu bờ biển trước bão theo mùa.", "mangrove forest coastline", "climate resilience", "khả năng chống chịu khí hậu"),
                w("irrigate", "/ˈɪrɪɡeɪt/", "verb", "tưới tiêu", "Drip systems irrigate orchards precisely with half the usual water.", "Hệ thống nhỏ giọt tưới vườn cây chính xác chỉ bằng một nửa lượng nước.", "drip irrigation farm", "irrigate farmland efficiently", "tưới tiêu đất nông nghiệp hiệu quả"),
            ],
        },
        {
            "topicId": "ielts_technology_society",
            "titleVi": "IELTS: Technology & Society",
            "iconName": "devices",
            "colorHex": "#2563EB",
            "words": [
                w("automation", "/ˌɔːtəˈmeɪʃn/", "noun", "sự tự động hóa", "Warehouse automation sped up sorting while requiring worker retraining.", "Tự động hóa kho bãi tăng tốc phân loại đồng thời đòi hỏi đào tạo lại nhân công.", "automated warehouse robotics", "workplace automation", "tự động hóa nơi làm việc"),
                w("surveillance", "/səˈveɪləns/", "noun", "sự giám sát theo dõi", "Lawmakers debated strict limits on public biometric surveillance.", "Các nhà làm luật tranh luận giới hạn chặt chẽ về giám sát sinh trắc học công cộng.", "security privacy shield", "digital surveillance", "giám sát kỹ thuật số"),
                w("disruptive", "/dɪsˈrʌptɪv/", "adjective", "tạo đột phá đảo lộn thị trường", "Mobile payments became a disruptive innovation across small retail shops.", "Thanh toán di động trở thành đổi mới mang tính đột phá tại các cửa hàng nhỏ.", "contactless mobile payment", "disruptive innovation", "đổi mới mang tính đột phá"),
                w("cybersecurity", "/ˌsaɪbəsɪˈkjʊərəti/", "noun", "an ninh mạng", "Hospitals invest heavily in cybersecurity to safeguard patient records.", "Bệnh viện đầu tư mạnh vào an ninh mạng để bảo vệ hồ sơ bệnh nhân.", "digital padlock network", "strengthen cybersecurity", "tăng cường an ninh mạng"),
                w("connectivity", "/ˌkɒnekˈtɪvəti/", "noun", "khả năng kết nối mạng", "Rural fiber networks improved connectivity for remote classrooms.", "Mạng cáp quang nông thôn cải thiện kết nối cho lớp học vùng xa.", "fiber optic signal globe", "broadband connectivity", "kết nối băng thông rộng"),
                w("obsolete", "/ˌɒbsəˈliːt/", "adjective", "lỗi thời; hết thời", "Cloud backups quickly rendered floppy disks completely obsolete.", "Sao lưu đám mây nhanh chóng khiến đĩa mềm trở nên hoàn toàn lỗi thời.", "vintage floppy beside ssd", "become obsolete", "trở nên lỗi thời"),
                w("ubiquity", "/juːˈbɪkwəti/", "noun", "sự hiện diện phổ biến khắp nơi", "The ubiquity of smartphones changed how travelers navigate unfamiliar streets.", "Sự phổ biến khắp nơi của smartphone thay đổi cách du khách tìm đường phố lạ.", "traveler using phone map", "growing ubiquity", "sự phổ biến ngày càng tăng"),
                w("telecommuting", "/ˌtelɪkəˈmjuːtɪŋ/", "noun", "làm việc từ xa qua mạng", "Flexible telecommuting reduced peak-hour highway congestion significantly.", "Làm việc từ xa linh hoạt giảm đáng kể ùn tắc cao tốc giờ cao điểm.", "laptop home office window", "adopt telecommuting", "áp dụng làm việc từ xa"),
                w("digital divide", "/ˌdɪdʒɪtl dɪˈvaɪd/", "noun", "khoảng cách tiếp cận số", "Community tablet lending helps close the rural digital divide.", "Cho mượn máy tính bảng cộng đồng giúp thu hẹp khoảng cách số nông thôn.", "student tablet classroom", "bridge the digital divide", "thu hẹp khoảng cách số"),
                w("ethical AI", "/ˈeθɪkl eɪ aɪ/", "noun", "AI có đạo đức trách nhiệm", "Engineers audit training datasets to build fairer ethical AI tools.", "Kỹ sư kiểm tra tập dữ liệu huấn luyện để xây dựng công cụ AI có đạo đức hơn.", "transparent circuit balance", "ethical AI governance", "quản trị AI có đạo đức"),
                w("misinformation", "/ˌmɪsɪnfəˈmeɪʃn/", "noun", "thông tin sai lệch", "Media classes equip teens to spot viral health misinformation quickly.", "Lớp kỹ năng truyền thông trang bị cho thanh thiếu niên khả năng nhận diện tin sai lệch.", "fact check stamp news", "combat misinformation", "chống thông tin sai lệch"),
                w("interconnected", "/ˌɪntəkəˈnektɪd/", "adjective", "kết nối chằng chịt liên thông", "Supply alerts travel quickly across an interconnected global economy.", "Cảnh báo chuỗi cung ứng lan truyền nhanh qua nền kinh tế toàn cầu liên kết.", "glowing world network lines", "interconnected world", "thế giới kết nối chặt chẽ"),
                w("augment", "/ɔːɡˈment/", "verb", "bổ trợ; nâng cao thêm", "Speech captions augment live lectures for international students.", "Phụ đề lời nói bổ trợ cho bài giảng trực tiếp cho sinh viên quốc tế.", "smart captions lecture screen", "augment human capability", "nâng cao năng lực con người"),
                w("screen addiction", "/skriːn əˈdɪkʃn/", "noun", "nghiện màn hình", "App timers help teenagers manage evening screen addiction gently.", "Bộ hẹn giờ ứng dụng giúp thanh thiếu niên kiểm soát chứng nghiện màn hình buổi tối.", "phone timer focus lock", "curb screen addiction", "kiềm chế nghiện màn hình"),
                w("biometric", "/ˌbaɪəʊˈmetrɪk/", "adjective", "thuộc sinh trắc học", "Airports test biometric boarding gates to shorten queue times.", "Sân bay thử nghiệm cổng lên máy bay sinh trắc học để rút ngắn thời gian xếp hàng.", "airport digital boarding scan", "biometric verification", "xác thực sinh trắc học"),
                w("virtual reality", "/ˌvɜːtʃuəl riˈæləti/", "noun", "thực tế ảo", "Medical schools use virtual reality to practice rare surgical steps.", "Trường y dùng thực tế ảo để thực hành các bước phẫu thuật hiếm gặp.", "vr headset training", "immersive virtual reality", "thực tế ảo sống động"),
            ],
        },
        {
            "topicId": "ielts_education_research",
            "titleVi": "IELTS: Education & Research",
            "iconName": "school",
            "colorHex": "#7C3AED",
            "words": [
                w("curriculum", "/kəˈrɪkjələm/", "noun", "chương trình giảng dạy", "Schools updated the science curriculum to emphasize hands-on inquiry.", "Nhà trường cập nhật chương trình khoa học để nhấn mạnh thực hành khám phá.", "school syllabus books", "revise the curriculum", "điều chỉnh chương trình học"),
                w("pedagogy", "/ˈpedəɡɒdʒi/", "noun", "phương pháp sư phạm", "Active-learning pedagogy keeps university seminars lively and participatory.", "Phương pháp sư phạm học chủ động giúp hội thảo đại học sinh động và tương tác.", "professor seminar group", "modern pedagogy", "sư phạm hiện đại"),
                w("literacy", "/ˈlɪtərəsi/", "noun", "năng lực đọc viết; hiểu biết nền tảng", "Early bedtime reading strengthens lifelong childhood literacy.", "Đọc sách trước khi ngủ sớm củng cố năng lực đọc viết suốt đời cho trẻ.", "child reading storybook", "promote literacy rates", "nâng cao tỷ lệ biết chữ"),
                w("vocational", "/vəʊˈkeɪʃənl/", "adjective", "thuộc đào tạo nghề", "Vocational colleges partner with workshops to guarantee paid apprenticeships.", "Trường nghề hợp tác với xưởng sản xuất để đảm bảo thực tập hưởng lương.", "apprentice engineering workshop", "vocational training", "đào tạo nghề"),
                w("rote learning", "/ˈrəʊt lɜːnɪŋ/", "noun", "lối học vẹt thuộc lòng", "Case discussions replace passive rote learning with problem-solving.", "Thảo luận tình huống thay thế lối học vẹt thụ động bằng giải quyết vấn đề.", "students solving puzzle board", "move beyond rote learning", "vượt khỏi lối học vẹt"),
                w("critical thinking", "/ˌkrɪtɪkl ˈθɪŋkɪŋ/", "noun", "tư duy phản biện", "Evaluating conflicting editorials sharpens students' critical thinking.", "Đánh giá các bài xã luận trái chiều mài sắc tư duy phản biện của học sinh.", "comparing two articles", "foster critical thinking", "nuôi dưỡng tư duy phản biện"),
                w("tuition", "/tjuˈɪʃn/", "noun", "học phí", "Need-based grants cover full tuition for first-generation students.", "Học bổng theo hoàn cảnh trang trải toàn bộ học phí cho sinh viên thế hệ đầu.", "university campus library", "rising tuition fees", "học phí tăng cao"),
                w("drop-out rate", "/ˈdrɒp aʊt reɪt/", "noun", "tỷ lệ bỏ học", "Peer mentoring noticeably lowered the first-year drop-out rate.", "Cố vấn đồng trang lứa giúp giảm rõ rệt tỷ lệ bỏ học năm nhất.", "students graduating cap", "reduce the drop-out rate", "giảm tỷ lệ bỏ học"),
                w("peer review", "/ˈpɪə rɪvjuː/", "noun", "đánh giá phản biện ngang hàng", "Rigorous peer review catches statistical flaws before publication.", "Phản biện ngang hàng nghiêm ngặt phát hiện sai sót thống kê trước khi xuất bản.", "academic paper annotations", "undergo peer review", "trải qua phản biện chuyên môn"),
                w("longitudinal", "/ˌlɒŋɡɪˈtjuːdɪnl/", "adjective", "theo dõi dài hạn theo thời gian", "A ten-year longitudinal study tracked bilingual vocabulary growth.", "Nghiên cứu theo dõi mười năm ghi nhận sự phát triển từ vựng song ngữ.", "timeline calendar decades", "longitudinal study", "nghiên cứu dọc theo thời gian"),
                w("scholarship", "/ˈskɒləʃɪp/", "noun", "học bổng; học thuật", "She won a full postgraduate scholarship in environmental engineering.", "Cô ấy giành học bổng sau đại học toàn phần ngành kỹ thuật môi trường.", "graduation diploma ribbon", "award a scholarship", "trao học bổng"),
                w("multidisciplinary", "/ˌmʌltiˈdɪsəplɪnəri/", "adjective", "đa ngành; liên ngành", "Climate centers assemble multidisciplinary teams of economists and ecologists.", "Trung tâm khí hậu tập hợp đội ngũ đa ngành gồm nhà kinh tế và sinh thái học.", "interdisciplinary round table", "multidisciplinary approach", "cách tiếp cận đa ngành"),
                w("attainment", "/əˈteɪnmənt/", "noun", "thành tích đạt được", "Quiet study spaces correlate with higher educational attainment.", "Không gian học yên tĩnh tương quan với thành tích học tập cao hơn.", "quiet library reading desk", "academic attainment", "thành tích học thuật"),
                w("enrolment", "/ɪnˈrəʊlmənt/", "noun", "sự ghi danh nhập học", "Online evening courses boosted adult enrolment across rural provinces.", "Khóa học trực tuyến buổi tối thúc đẩy lượng ghi danh người lớn ở các tỉnh.", "student registering laptop", "university enrolment", "tuyển sinh đại học"),
                w("plagiarize", "/ˈpleɪdʒəraɪz/", "verb", "đạo văn; sao chép ý", "Universities warn freshmen never to plagiarize uncredited passages.", "Các trường đại học cảnh báo tân sinh viên không bao giờ đạo văn đoạn trích thiếu nguồn.", "writing original essay", "refuse to plagiarize", "không đạo văn"),
                w("retention", "/rɪˈtenʃn/", "noun", "khả năng ghi nhớ lưu giữ", "Spaced repetition improves long-term vocabulary retention dramatically.", "Lặp lại ngắt quãng cải thiện khả năng ghi nhớ từ vựng dài hạn vượt trội.", "flashcard study notes", "memory retention", "khả năng lưu giữ trí nhớ"),
            ],
        },
        {
            "topicId": "ielts_economy_globalization",
            "titleVi": "IELTS: Economy & Globalization",
            "iconName": "public",
            "colorHex": "#BE123C",
            "words": [
                w("globalization", "/ˌɡləʊbəlaɪˈzeɪʃn/", "noun", "toàn cầu hóa", "Economic globalization linked regional suppliers into seamless networks.", "Toàn cầu hóa kinh tế kết nối nhà cung ứng khu vực thành mạng lưới liền mạch.", "container ship globe", "economic globalization", "toàn cầu hóa kinh tế"),
                w("outsourcing", "/ˈaʊtsɔːsɪŋ/", "noun", "thuê ngoài dịch vụ", "Careful quality standards matter when outsourcing software testing.", "Tiêu chuẩn chất lượng chặt chẽ rất quan trọng khi thuê ngoài kiểm thử phần mềm.", "global remote collaboration", "strategic outsourcing", "thuê ngoài chiến lược"),
                w("tariff", "/ˈtærɪf/", "noun", "thuế quan xuất nhập khẩu", "Removing agricultural tariffs lowered grocery prices for households.", "Gỡ bỏ thuế quan nông sản giúp giảm giá thực phẩm cho hộ gia đình.", "shipping port customs", "impose import tariffs", "áp thuế quan nhập khẩu"),
                w("supply chain", "/səˈplaɪ tʃeɪn/", "noun", "chuỗi cung ứng", "Regional warehouses make the food supply chain far more resilient.", "Kho hàng khu vực giúp chuỗi cung ứng thực phẩm vững vàng hơn nhiều.", "logistics cargo containers", "resilient supply chain", "chuỗi cung ứng bền bỉ"),
                w("prosperity", "/prɒˈsperəti/", "noun", "sự thịnh vượng", "Inclusive education lays the groundwork for shared economic prosperity.", "Giáo dục bao trùm đặt nền móng cho sự thịnh vượng kinh tế chung.", "vibrant sunlit skyline", "economic prosperity", "thịnh vượng kinh tế"),
                w("consumerism", "/kənˈsjuːmərɪzəm/", "noun", "chủ nghĩa tiêu dùng", "Repair cafes challenge throwaway consumerism in modern cities.", "Quán cà phê sửa đồ thách thức chủ nghĩa tiêu dùng vứt bỏ ở đô thị hiện đại.", "repairing broken clock", "curb excessive consumerism", "hạn chế tiêu dùng quá mức"),
                w("commodity", "/kəˈmɒdəti/", "noun", "hàng hóa thiết yếu; nông sản thô", "Clean freshwater is rapidly becoming a scarce global commodity.", "Nước ngọt sạch đang nhanh chóng trở thành mặt hàng khan hiếm toàn cầu.", "grain sacks market port", "staple commodity", "hàng hóa thiết yếu"),
                w("multinational", "/ˌmʌltiˈnæʃnəl/", "adjective", "đa quốc gia", "A multinational consortium funded the high-speed rail corridor.", "Một liên minh đa quốc gia tài trợ hành lang đường sắt cao tốc.", "flags glass headquarters", "multinational corporation", "tập đoàn đa quốc gia"),
                w("socioeconomic", "/ˌsəʊsiəʊˌiːkəˈnɒmɪk/", "adjective", "thuộc kinh tế - xã hội", "Public transit narrows gaps across socioeconomic backgrounds.", "Giao thông công cộng thu hẹp khoảng cách giữa các tầng lớp kinh tế xã hội.", "commuters subway station", "socioeconomic status", "vị thế kinh tế xã hội"),
                w("stagnation", "/stæɡˈneɪʃn/", "noun", "sự trì trệ kinh tế", "Research tax credits pulled regional manufacturing out of stagnation.", "Ưu đãi thuế nghiên cứu kéo ngành sản xuất khu vực thoát khỏi trì trệ.", "restarting factory turbine", "economic stagnation", "trì trệ kinh tế"),
                w("incentive scheme", "/ɪnˈsentɪv skiːm/", "noun", "cơ chế khuyến khích", "The green incentive scheme rewards commuters cycling to metro stations.", "Cơ chế khuyến khích xanh thưởng cho người đạp xe tới ga tàu điện.", "city bike metro rack", "launch an incentive scheme", "triển khai cơ chế khuyến khích"),
                w("privatization", "/ˌpraɪvətaɪˈzeɪʃn/", "noun", "tư nhân hóa", "Economists debated whether utility privatization improves rural service.", "Nhà kinh tế tranh luận liệu tư nhân hóa tiện ích có cải thiện dịch vụ nông thôn.", "power grid maintenance", "debate privatization", "tranh luận về tư nhân hóa"),
                w("protectionism", "/prəˈtekʃənɪzəm/", "noun", "chủ nghĩa bảo hộ thương mại", "Strict protectionism can shelter infant industries yet raise retail costs.", "Bảo hộ thương mại chặt có thể che chở ngành non trẻ nhưng làm tăng giá bán lẻ.", "customs port barrier", "trade protectionism", "bảo hộ thương mại"),
                w("export-oriented", "/ˈekspɔːt ˈɔːrientɪd/", "adjective", "hướng tới xuất khẩu", "Export-oriented farms adopted international cold-packaging standards.", "Trang trại hướng xuất khẩu áp dụng chuẩn đóng gói lạnh quốc tế.", "cargo plane crates", "export-oriented economy", "nền kinh tế hướng xuất khẩu"),
                w("remittance", "/rɪˈmɪtəns/", "noun", "kiều hối; tiền chuyển về", "Family remittances often fund small businesses and college tuition.", "Kiều hối gia đình thường tài trợ kinh doanh nhỏ và học phí đại học.", "bank transfer mobile", "overseas remittances", "lượng kiều hối từ nước ngoài"),
                w("entrepreneurship", "/ˌɒntrəprəˈnɜːʃɪp/", "noun", "tinh thần khởi nghiệp", "University incubators nurture youth entrepreneurship in clean tech.", "Vườn ươm đại học nuôi dưỡng tinh thần khởi nghiệp trẻ trong công nghệ sạch.", "startup founders workshop", "foster entrepreneurship", "thúc đẩy khởi nghiệp"),
            ],
        },
        {
            "topicId": "ielts_abstract_argumentative",
            "titleVi": "IELTS: Abstract & Argumentative",
            "iconName": "gavel",
            "colorHex": "#9F1239",
            "words": [
                w("predominantly", "/prɪˈdɒmɪnəntli/", "adverb", "chủ yếu; phần lớn", "The survey respondents were predominantly university graduates.", "Những người trả lời khảo sát phần lớn là sinh viên đã tốt nghiệp đại học.", "pie chart majority", "predominantly driven by", "chủ yếu được thúc đẩy bởi"),
                w("exacerbate", "/ɪɡˈzæsəbeɪt/", "verb", "làm trầm trọng thêm", "Unplanned paving can exacerbate seasonal urban flooding.", "Việc bê tông hóa thiếu quy hoạch có thể làm ngập úng đô thị nặng thêm.", "rainy city street drain", "exacerbate the problem", "làm vấn đề trầm trọng thêm"),
                w("alleviate", "/əˈliːvieɪt/", "verb", "làm dịu bớt; giảm nhẹ", "Extended library hours alleviate exam-season crowding.", "Mở rộng giờ mở cửa thư viện giảm bớt tình trạng quá tải mùa thi.", "quiet spacious library", "alleviate poverty", "giảm nghèo đói"),
                w("inevitable", "/ɪnˈevɪtəbl/", "adjective", "tất yếu; khó tránh khỏi", "Periodic curriculum updates are an inevitable part of rapid tech change.", "Cập nhật chương trình định kỳ là điều tất yếu của biến đổi công nghệ nhanh.", "turning hourglass sand", "inevitable consequence", "hệ quả tất yếu"),
                w("detrimental", "/ˌdetrɪˈmentl/", "adjective", "có hại; bất lợi", "Chronic sleep deprivation is detrimental to memory consolidation.", "Thiếu ngủ kinh niên gây hại nghiêm trọng cho việc củng cố trí nhớ.", "exhausted desk lamp night", "have a detrimental effect", "gây tác động có hại"),
                w("paramount", "/ˈpærəmaʊnt/", "adjective", "tối quan trọng; hàng đầu", "User privacy remains of paramount importance in offline dictionaries.", "Quyền riêng tư người dùng luôn có tầm quan trọng hàng đầu trong từ điển ngoại tuyến.", "summit flag peak", "of paramount importance", "có tầm quan trọng tối thượng"),
                w("counteract", "/ˌkaʊntərˈækt/", "verb", "đối kháng lại; hóa giải", "Brief stretching helps counteract hours spent at a desk.", "Giãn cơ ngắn giúp hóa giải tác hại của nhiều giờ ngồi bàn làm việc.", "stretching arms desk", "counteract the negative effect", "hóa giải tác động tiêu cực"),
                w("viable", "/ˈvaɪəbl/", "adjective", "khả thi; đáng cân nhắc", "Rail freight offers a viable alternative to long-haul diesel trucks.", "Vận tải đường sắt mang lại phương án thay thế khả thi cho xe tải đường dài.", "cargo freight train", "viable alternative", "phương án thay thế khả thi"),
                w("contend", "/kənˈtend/", "verb", "lập luận cho rằng", "Some educators contend that shorter, daily quizzes aid mastery best.", "Một số nhà giáo dục lập luận rằng bài kiểm tra ngắn mỗi ngày giúp nắm vững bài nhất.", "scholar debating table", "contend that", "lập luận rằng"),
                w("ramification", "/ˌræmɪfɪˈkeɪʃn/", "noun", "hệ lụy kéo theo", "Planners weighed every social ramification before closing the bridge.", "Nhà quy hoạch cân nhắc mọi hệ lụy xã hội trước khi đóng cầu.", "branching river delta", "economic ramifications", "các hệ lụy kinh tế"),
                w("warranted", "/ˈwɒrəntɪd/", "adjective", "có cơ sở chính đáng", "Independent oversight is fully warranted when handling sensitive biometrics.", "Giám sát độc lập hoàn toàn chính đáng khi xử lý dữ liệu sinh trắc học nhạy cảm.", "balanced scale stamp", "fully warranted", "hoàn toàn chính đáng"),
                w("undeniable", "/ˌʌndɪˈnaɪəbl/", "adjective", "không thể phủ nhận", "There is an undeniable link between reading volume and writing fluency.", "Có mối liên hệ không thể phủ nhận giữa lượng đọc và độ trôi chảy khi viết.", "books stacked staircase", "undeniable fact", "sự thật không thể chối cãi"),
                w("conducive", "/kənˈdjuːsɪv/", "adjective", "tạo điều kiện thuận lợi cho", "Warm desk lighting is conducive to calm evening study.", "Ánh sáng bàn ấm áp tạo điều kiện thuận lợi cho việc học buổi tối êm dịu.", "cozy study lamp desk", "conducive to learning", "thuận lợi cho việc học"),
                w("unprecedented", "/ʌnˈpresɪdentɪd/", "adjective", "chưa từng có tiền lệ", "Open educational platforms offer unprecedented access to lectures globally.", "Nền tảng học mở mang lại khả năng tiếp cận bài giảng chưa từng có tiền lệ.", "global online classroom", "at an unprecedented pace", "với tốc độ chưa từng có"),
                w("stem from", "/stem frɒm/", "phrasal verb", "bắt nguồn từ", "Many pronunciation errors stem from guessing spelling patterns literally.", "Nhiều lỗi phát âm bắt nguồn từ việc đoán cách đọc theo mặt chữ.", "tree roots soil", "stem directly from", "bắt nguồn trực tiếp từ"),
                w("disproportionate", "/ˌdɪsprəˈpɔːʃənət/", "adjective", "mất cân xứng; không tương xứng", "Rising transit fares place a disproportionate burden on rural students.", "Giá vé đi lại tăng đặt gánh nặng không tương xứng lên sinh viên ngoại thành.", "unbalanced seesaw weight", "disproportionate impact", "tác động mất cân xứng"),
            ],
        },
    ],
}

TOEIC_PACK = {
    "level": "TOEIC",
    "titleVi": "Luyện thi TOEIC Công sở",
    "descriptionVi": "Từ vựng và collocation thực chiến cho TOEIC Listening & Reading nơi doanh nghiệp.",
    "topics": [
        {
            "topicId": "toeic_business_meetings",
            "titleVi": "TOEIC: Business & Meetings",
            "iconName": "groups",
            "colorHex": "#B45309",
            "words": [
                w("agenda", "/əˈdʒendə/", "noun", "chương trình nghị sự cuộc họp", "Please circulate tomorrow's meeting agenda before five o'clock.", "Vui lòng gửi chương trình cuộc họp ngày mai trước năm giờ.", "printed meeting agenda", "circulate the agenda", "phổ biến lịch trình họp"),
                w("minutes", "/ˈmɪnɪts/", "noun", "biên bản cuộc họp", "The coordinator emailed the approved minutes to all attendees.", "Điều phối viên đã gửi email biên bản được duyệt cho mọi người tham dự.", "taking notes laptop meeting", "record the minutes", "ghi chép biên bản họp"),
                w("adjourn", "/əˈdʒɜːn/", "verb", "tạm dừng; kết thúc cuộc họp", "With all items settled, the chairperson moved to adjourn the session.", "Khi mọi mục đã xong, chủ tọa đề nghị kết thúc phiên họp.", "closing folder boardroom", "adjourn a meeting", "bế mạc cuộc họp"),
                w("quorum", "/ˈkwɔːrəm/", "noun", "số đại biểu tối thiểu hợp lệ", "We waited five minutes until the committee reached a quorum.", "Chúng tôi đợi năm phút cho đến khi ủy ban đủ túc số đại biểu.", "conference table chairs", "reach a quorum", "đạt đủ túc số"),
                w("unanimous", "/juːˈnænɪməs/", "adjective", "nhất trí hoàn toàn", "The board reached a unanimous decision to expand the Tokyo branch.", "Hội đồng đi đến quyết định nhất trí hoàn toàn về việc mở rộng chi nhánh Tokyo.", "boardroom raised hands", "unanimous decision", "quyết định nhất trí"),
                w("quarterly", "/ˈkwɔːtəli/", "adjective", "hằng quý (ba tháng/lần)", "Sales directors presented the quarterly revenue forecast on Monday.", "Giám đốc bán hàng trình bày dự báo doanh thu hằng quý vào thứ Hai.", "quarterly calendar chart", "quarterly review", "đánh giá hằng quý"),
                w("allocate", "/ˈæləkeɪt/", "verb", "phân bổ (ngân sách, thời gian)", "We should allocate twenty minutes for client Q&A at the end.", "Chúng ta nên dành ra hai mươi phút cho phần hỏi đáp khách hàng cuối buổi.", "timer pie chart desk", "allocate resources", "phân bổ nguồn lực"),
                w("chairperson", "/ˈtʃeəpɜːsn/", "noun", "chủ tọa cuộc họp", "The chairperson kept every speaker within their allotted slot.", "Chủ tọa giữ mọi người phát biểu đúng khung giờ được phân công.", "chairperson boardroom table", "act as chairperson", "đảm nhiệm vai trò chủ tọa"),
                w("briefing", "/ˈbriːfɪŋ/", "noun", "buổi họp giao ban ngắn", "Attend the morning briefing in Room 3B for updated safety rules.", "Tham dự buổi họp ngắn buổi sáng tại phòng 3B để cập nhật quy tắc an toàn.", "team huddle briefing", "morning briefing", "họp giao ban sáng"),
                w("consensus", "/kənˈsensəs/", "noun", "sự đồng thuận", "Hold an extra poll if the committee cannot build a consensus.", "Tổ chức bỏ phiếu bổ sung nếu ủy ban chưa đạt được đồng thuận.", "team agreeing coffee", "build a consensus", "xây dựng đồng thuận"),
                w("postpone", "/pəˈspəʊn/", "verb", "hoãn lại", "Due to flight delays, management decided to postpone the workshop.", "Do chuyến bay trễ, ban quản lý quyết định hoãn buổi hội thảo.", "rescheduled calendar date", "postpone until further notice", "hoãn cho tới khi có thông báo"),
                w("venue", "/ˈvenjuː/", "noun", "địa điểm tổ chức", "The downtown hotel offers a spacious venue for three hundred guests.", "Khách sạn trung tâm cung cấp địa điểm rộng rãi cho ba trăm khách.", "modern conference hall", "book a conference venue", "đặt địa điểm hội nghị"),
                w("attendee", "/əˌtenˈdiː/", "noun", "người tham dự", "Every registered attendee will receive a printed welcome packet.", "Mỗi người tham dự đã đăng ký sẽ nhận bộ tài liệu chào mừng in sẵn.", "conference badge lanyard", "registered attendee", "người tham dự đã đăng ký"),
                w("teleconference", "/ˈtelɪkɒnfərəns/", "noun", "cuộc họp trực tuyến từ xa", "Join the regional teleconference via the encrypted link at nine.", "Tham gia họp trực tuyến khu vực qua liên kết mã hóa lúc chín giờ.", "video call laptop office", "hold a teleconference", "tổ chức họp từ xa"),
                w("action item", "/ˈækʃn ˈaɪtəm/", "noun", "đầu việc cần thực hiện sau họp", "Assign each action item a clear owner and target completion date.", "Gán cho mỗi đầu việc một người phụ trách và ngày hoàn thành rõ ràng.", "task checklist pen", "assign action items", "phân công đầu việc"),
                w("memo", "/ˈmeməʊ/", "noun", "thông báo nội bộ", "Read the HR memo regarding revised holiday office hours.", "Đọc thông báo nội bộ nhân sự về giờ làm việc dịp lễ điều chỉnh.", "office notice paper", "internal memo", "thông báo nội bộ"),
            ],
        },
        {
            "topicId": "toeic_negotiation_deals",
            "titleVi": "TOEIC: Negotiation & Deals",
            "iconName": "handshake",
            "colorHex": "#D97706",
            "words": [
                w("contract", "/ˈkɒntrækt/", "noun", "hợp đồng", "Legal counsel reviewed every clause before signing the annual contract.", "Pháp chế rà soát từng điều khoản trước khi ký hợp đồng thường niên.", "signing business contract", "renew a contract", "gia hạn hợp đồng"),
                w("clause", "/klɔːz/", "noun", "điều khoản hợp đồng", "Please clarify the late-delivery penalty clause in section four.", "Vui lòng làm rõ điều khoản phạt giao chậm ở mục bốn.", "highlighted contract line", "confidentiality clause", "điều khoản bảo mật"),
                w("compromise", "/ˈkɒmprəmaɪz/", "noun", "sự thỏa hiệp đôi bên cùng lợi", "Both suppliers reached a fair compromise on minimum order sizes.", "Hai nhà cung cấp đạt được thỏa hiệp công bằng về lượng đặt tối thiểu.", "handshake agreement desk", "reach a compromise", "đạt được thỏa hiệp"),
                w("concession", "/kənˈseʃn/", "noun", "sự nhượng bộ trong đàm phán", "Offering free training was a smart concession that closed the deal.", "Tặng kèm đào tạo miễn phí là nhượng bộ khéo giúp chốt thương vụ.", "business partners talking", "make a concession", "đưa ra nhượng bộ"),
                w("bid", "/bɪd/", "noun", "hồ sơ dự thầu; mức giá chào", "Our engineering partner submitted the lowest qualifying bid yesterday.", "Đối tác kỹ thuật của chúng tôi đã nộp hồ sơ dự thầu đạt chuẩn thấp nhất hôm qua.", "sealed tender folder", "submit a bid", "nộp hồ sơ dự thầu"),
                w("proposal", "/prəˈpəʊzl/", "noun", "bản đề xuất thương mại", "Attach the pricing breakdown to your formal service proposal.", "Đính kèm bảng chiết tính giá vào bản đề xuất dịch vụ chính thức.", "bound proposal cover", "submit a proposal", "gửi bản đề xuất"),
                w("terms", "/tɜːmz/", "noun", "các điều kiện thỏa thuận", "Standard payment terms allow net settlement within thirty days.", "Điều khoản thanh toán chuẩn cho phép quyết toán trong ba mươi ngày.", "invoice payment terms", "agree on terms", "thống nhất điều khoản"),
                w("mutual", "/ˈmjuːtʃuəl/", "adjective", "lẫn nhau; song phương", "The partnership was built on mutual benefit and transparent reporting.", "Quan hệ đối tác xây dựng trên lợi ích song phương và báo cáo minh bạch.", "two hands handshake", "mutual agreement", "thỏa thuận chung đôi bên"),
                w("counteroffer", "/ˈkaʊntərɒfər/", "noun", "đề xuất đáp trả giá mới", "The buyer replied with a reasonable counteroffer for bulk shipping.", "Bên mua phản hồi bằng mức giá đề nghị lại hợp lý cho vận chuyển số lượng lớn.", "negotiation calculator desk", "make a counteroffer", "đưa ra đề nghị đối ứng"),
                w("endorse", "/ɪnˈdɔːs/", "verb", "tán thành; ký xác nhận", "Both directors must endorse the revised licensing agreement.", "Cả hai giám đốc phải ký xác nhận thỏa thuận cấp phép sửa đổi.", "official approval stamp", "endorse an agreement", "phê chuẩn thỏa thuận"),
                w("stipulate", "/ˈstɪpjuleɪt/", "verb", "quy định rõ trong văn bản", "The warranty guidelines stipulate free part replacement for two years.", "Hướng dẫn bảo hành quy định rõ thay linh kiện miễn phí trong hai năm.", "contract policy clause", "stipulate clearly", "quy định rõ ràng"),
                w("warranty", "/ˈwɒrənti/", "noun", "chứng nhận bảo hành", "Keep your serial receipt to claim the manufacturer's warranty.", "Giữ hóa đơn số sê-ri để yêu cầu bảo hành chính hãng.", "product warranty card", "extended warranty", "bảo hành mở rộng"),
                w("merger", "/ˈmɜːdʒər/", "noun", "thương vụ sáp nhập", "The regional merger combined two complementary logistics networks.", "Thương vụ sáp nhập khu vực kết hợp hai mạng lưới hậu cần bổ trợ nhau.", "two puzzle pieces joining", "corporate merger", "sáp nhập doanh nghiệp"),
                w("liability", "/ˌlaɪəˈbɪləti/", "noun", "trách nhiệm pháp lý; nghĩa vụ nợ", "Cargo insurance caps carrier liability during severe storms.", "Bảo hiểm hàng hóa giới hạn trách nhiệm người vận chuyển khi bão lớn.", "cargo protection umbrella", "limit liability", "giới hạn trách nhiệm pháp lý"),
                w("renew", "/rɪˈnjuː/", "verb", "gia hạn", "Clients usually renew maintenance plans before the fourth quarter.", "Khách hàng thường gia hạn gói bảo trì trước quý tư.", "calendar renewal mark", "renew a subscription", "gia hạn gói dịch vụ"),
                w("binding", "/ˈbaɪndɪŋ/", "adjective", "có giá trị ràng buộc pháp lý", "Once countersigned, the settlement document becomes legally binding.", "Khi hai bên ký đối ứng, văn bản thỏa thuận trở nên có hiệu lực ràng buộc.", "wax seal signed paper", "legally binding", "ràng buộc về mặt pháp lý"),
            ],
        },
        {
            "topicId": "toeic_logistics_operations",
            "titleVi": "TOEIC: Logistics & Operations",
            "iconName": "local_shipping",
            "colorHex": "#0F766E",
            "words": [
                w("inventory", "/ˈɪnvəntri/", "noun", "hàng tồn kho; bảng kiểm kê", "Barcode scanners keep warehouse inventory counts accurate daily.", "Máy quét mã vạch giúp số liệu tồn kho cập nhật chính xác mỗi ngày.", "warehouse shelves barcode", "manage inventory", "quản lý tồn kho"),
                w("shipment", "/ˈʃɪpmənt/", "noun", "lô hàng vận chuyển", "Your replacement parts shipment left the hub early this morning.", "Lô hàng linh kiện thay thế của bạn đã rời kho trung tâm sáng sớm nay.", "packed shipping pallets", "track a shipment", "theo dõi lô hàng"),
                w("dispatch", "/dɪˈspætʃ/", "verb", "điều phối; gửi hàng đi", "Couriers dispatch express parcels within two hours of confirmation.", "Đơn vị giao nhận điều phối bưu kiện hỏa tốc trong vòng hai giờ sau xác nhận.", "delivery van loading dock", "dispatch promptly", "gửi đi kịp thời"),
                w("warehouse", "/ˈweəhaʊs/", "noun", "nhà kho", "The automated warehouse sorts four thousand cartons per hour.", "Nhà kho tự động phân loại bốn ngàn thùng hàng mỗi giờ.", "modern storage warehouse", "distribution warehouse", "kho phân phối hàng"),
                w("merchandise", "/ˈmɜːtʃəndaɪs/", "noun", "hàng hóa thương mại", "Inspect fragile merchandise immediately upon delivery arrival.", "Kiểm tra hàng hóa dễ vỡ ngay khi đơn hàng vừa tới nơi.", "retail boxed goods", "fragile merchandise", "hàng hóa dễ vỡ"),
                w("consignment", "/kənˈsaɪnmənt/", "noun", "lô hàng ký gửi", "Customs cleared the medical equipment consignment ahead of schedule.", "Hải quan đã thông quan lô hàng thiết bị y tế sớm hơn dự kiến.", "freight cargo labels", "freight consignment", "lô hàng vận tải"),
                w("invoice", "/ˈɪnvɔɪs/", "noun", "hóa đơn thanh toán", "Match each packing slip against the supplier's itemized invoice.", "Đối chiếu từng phiếu đóng gói với hóa đơn chi tiết của nhà cung cấp.", "printed itemized invoice", "issue an invoice", "xuất hóa đơn"),
                w("procurement", "/prəˈkjʊəmənt/", "noun", "quy trình mua hàng", "Centralized procurement lowers packaging costs across branches.", "Thu mua tập trung giúp giảm chi phí bao bì cho toàn bộ chi nhánh.", "supply order dashboard", "streamline procurement", "tinh gọn quy trình mua hàng"),
                w("bottleneck", "/ˈbɒtlnek/", "noun", "điểm nghẽn cổ chai", "Adding a second scanning station cleared the afternoon shipping bottleneck.", "Thêm trạm quét thứ hai giúp giải tỏa điểm nghẽn giao hàng buổi chiều.", "smooth conveyor flow", "eliminate a bottleneck", "gỡ bỏ điểm nghẽn"),
                w("defective", "/dɪˈfektɪv/", "adjective", "bị lỗi; hỏng hóc", "Sort out any defective units before sealing retail cartons.", "Loại bỏ mọi sản phẩm bị lỗi trước khi niêm phong thùng bán lẻ.", "quality inspector badge", "replace defective goods", "đổi trả hàng lỗi"),
                w("courier", "/ˈkʊriər/", "noun", "nhân viên / dịch vụ chuyển phát", "The local courier requires a signature for high-value parcels.", "Đơn vị chuyển phát nội địa yêu cầu chữ ký cho bưu kiện giá trị cao.", "delivery courier parcel", "express courier service", "dịch vụ chuyển phát nhanh"),
                w("freight", "/freɪt/", "noun", "hàng hóa vận tải đường dài", "Rail freight cuts fuel expenses on cross-country deliveries.", "Vận tải đường sắt giảm chi phí nhiên liệu cho tuyến xuyên quốc gia.", "intermodal cargo train", "air and sea freight", "vận tải hàng không và đường biển"),
                w("customs", "/ˈkʌstəmz/", "noun", "cơ quan hải quan", "Complete accurate commercial forms to speed goods through customs.", "Điền biểu mẫu thương mại chính xác để hàng qua hải quan nhanh hơn.", "passport customs checkpoint", "clear customs", "thông quan hàng hóa"),
                w("stockpile", "/ˈstɒkpaɪl/", "verb", "tích trữ dự phòng", "Retailers stockpile winter coats ahead of the peak shopping season.", "Nhà bán lẻ tích trữ áo khoác mùa đông trước mùa mua sắm cao điểm.", "neatly stacked boxes", "stockpile essential supplies", "tích trữ vật tư thiết yếu"),
                w("turnaround", "/ˈtɜːnəraʊnd/", "noun", "thời gian xử lý hoàn tất", "Upgraded printers improved order turnaround by thirty percent.", "Máy in nâng cấp giúp cải thiện thời gian xử lý đơn hàng ba mươi phần trăm.", "fast stopwatch arrow", "quick turnaround time", "thời gian hoàn tất nhanh"),
                w("backorder", "/ˈbækɔːdər/", "noun", "đơn hàng chờ nhập thêm", "Popular desk lamps are currently on backorder until next Tuesday.", "Mẫu đèn bàn bán chạy hiện đang chờ nhập hàng cho đến thứ Ba tới.", "store inventory restock", "placed on backorder", "đang chờ bổ sung hàng"),
            ],
        },
        {
            "topicId": "toeic_banking_budgeting",
            "titleVi": "TOEIC: Banking & Budgeting",
            "iconName": "account_balance",
            "colorHex": "#1D4ED8",
            "words": [
                w("reimburse", "/ˌriːɪmˈbɜːs/", "verb", "hoàn trả chi phí", "Accounting will reimburse approved travel receipts within five workdays.", "Kế toán sẽ hoàn trả hóa đơn công tác được duyệt trong vòng năm ngày làm việc.", "receipt reimbursement check", "reimburse travel expenses", "hoàn trả chi phí đi lại"),
                w("budget", "/ˈbʌdʒɪt/", "noun", "ngân sách", "The marketing team stayed comfortably within its third-quarter budget.", "Đội tiếp thị chi tiêu gọn gàng trong phạm vi ngân sách quý ba.", "notebook calculator budget", "within budget", "trong phạm vi ngân sách"),
                w("overhead", "/ˈəʊvəhed/", "noun", "chi phí vận hành cố định", "Sharing office space sharply reduced monthly administrative overhead.", "Chia sẻ không gian văn phòng giúp giảm mạnh chi phí cố định hằng tháng.", "modern coworking desk", "reduce overhead costs", "cắt giảm chi phí vận hành"),
                w("revenue", "/ˈrevənjuː/", "noun", "doanh thu", "Subscription plans generated steady recurring revenue all year.", "Các gói thuê bao tạo doanh thu định kỳ ổn định suốt cả năm.", "ascending bar chart green", "annual revenue", "doanh thu hằng năm"),
                w("expenditure", "/ɪkˈspendɪtʃər/", "noun", "khoản chi tiêu", "Quarterly audits track equipment expenditure across every regional branch.", "Kiểm toán quý theo dõi chi tiêu thiết bị tại từng chi nhánh khu vực.", "financial ledger review", "capital expenditure", "chi tiêu vốn đầu tư"),
                w("statement", "/ˈsteɪtmənt/", "noun", "sao kê tài khoản", "Review your monthly corporate card statement for unexpected charges.", "Kiểm tra sao kê thẻ công ty hằng tháng để phát hiện khoản thu bất thường.", "bank statement folder", "monthly bank statement", "sao kê ngân hàng tháng"),
                w("installment", "/ɪnˈstɔːlmənt/", "noun", "khoản trả góp theo kỳ", "Zero-interest financing splits the equipment cost into twelve installments.", "Gói trả góp không lãi suất chia chi phí thiết bị thành mười hai kỳ.", "calendar payment schedule", "monthly installment", "khoản trả góp hằng tháng"),
                w("withdraw", "/wɪðˈdrɔː/", "verb", "rút tiền; thu hồi", "Cardholders may withdraw cash fee-free at partner ATMs.", "Chủ thẻ có thể rút tiền mặt miễn phí tại hệ thống ATM đối tác.", "clean atm keypad screen", "withdraw funds", "rút tiền từ tài khoản"),
                w("deposit", "/dɪˈpɒzɪt/", "noun", "khoản tiền đặt cọc / gửi vào", "A twenty percent refundable deposit confirms your corporate banquet hall.", "Khoản đặt cọc hai mươi phần trăm được hoàn lại giúp giữ sảnh tiệc công ty.", "safe bank counter", "security deposit", "tiền đặt cọc bảo đảm"),
                w("collateral", "/kəˈlætərəl/", "noun", "tài sản thế chấp", "Commercial loans often require machinery or property as collateral.", "Khoản vay thương mại thường yêu cầu máy móc hoặc bất động sản làm thế chấp.", "bank vault property", "provide collateral", "cung cấp tài sản thế chấp"),
                w("interest rate", "/ˈɪntrəst reɪt/", "noun", "lãi suất", "Lower central interest rates encouraged small firms to modernize gear.", "Lãi suất thấp hơn khuyến khích doanh nghiệp nhỏ nâng cấp máy móc.", "percentage icon finance", "fixed interest rate", "lãi suất cố định"),
                w("ledger", "/ˈledʒər/", "noun", "sổ cái kế toán", "Double-check every entry in the expense ledger before tax filing.", "Kiểm tra kỹ từng bút toán trong sổ cái chi phí trước khi khai thuế.", "clean accounting spreadsheet", "general ledger", "sổ cái tổng hợp"),
                w("arrears", "/əˈrɪəz/", "noun", "tiền quá hạn chưa thanh toán", "Automated reminders help clients settle accounts before falling into arrears.", "Lời nhắc tự động giúp khách thanh toán trước khi bị quá hạn nợ.", "gentle reminder invoice", "fall into arrears", "rơi vào tình trạng nợ quá hạn"),
                w("remuneration", "/rɪˌmjuːnəˈreɪʃn/", "noun", "thù lao; gói lương thưởng", "Competitive remuneration packages help retain senior technicians.", "Gói thù lao cạnh tranh giúp giữ chân các kỹ thuật viên dày dặn kinh nghiệm.", "benefit offer letter", "remuneration package", "gói lương thưởng đãi ngộ"),
                w("profitability", "/ˌprɒfɪtəˈbɪləti/", "noun", "khả năng sinh lời", "Trimming idle inventory boosted store profitability without raising prices.", "Giảm tồn kho ứ đọng giúp tăng khả năng sinh lời mà không cần tăng giá.", "upward green chart", "boost profitability", "nâng cao khả năng sinh lời"),
                w("disburse", "/dɪsˈbɜːs/", "verb", "giải ngân; chi trả quỹ", "Treasury will disburse approved research grants early next month.", "Bộ phận ngân quỹ sẽ giải ngân các khoản tài trợ nghiên cứu vào đầu tháng tới.", "signed check voucher", "disburse funds", "giải ngân vốn"),
            ],
        },
        {
            "topicId": "toeic_travel_hospitality",
            "titleVi": "TOEIC: Travel & Hospitality",
            "iconName": "flight",
            "colorHex": "#C2410C",
            "words": [
                w("itinerary", "/aɪˈtɪnərəri/", "noun", "lịch trình chuyến đi", "Print or save your updated flight itinerary before heading to the terminal.", "In hoặc lưu lịch trình bay mới nhất trước khi ra nhà ga.", "travel itinerary boarding pass", "detailed travel itinerary", "lịch trình du lịch chi tiết"),
                w("accommodation", "/əˌkɒməˈdeɪʃn/", "noun", "nơi lưu trú; chỗ ở", "Reserve hotel accommodation near the convention center well ahead.", "Đặt phòng lưu trú gần trung tâm hội nghị từ sớm.", "clean modern hotel room", "book accommodation", "đặt chỗ lưu trú"),
                w("complimentary", "/ˌkɒmplɪˈmentri/", "adjective", "miễn phí (dịch vụ kèm theo)", "Hotel guests enjoy a complimentary shuttle ride from Terminal Two.", "Khách lưu trú được hưởng xe đưa đón miễn phí từ Nhà ga số Hai.", "hotel welcome coffee cup", "complimentary breakfast", "bữa sáng miễn phí"),
                w("concierge", "/ˌkɒnsiˈeəʒ/", "noun", "nhân viên hỗ trợ khách hàng khách sạn", "Ask the front concierge for trusted restaurant recommendations nearby.", "Hỏi nhân viên hỗ trợ sảnh để được gợi ý nhà hàng uy tín gần đây.", "hotel lobby desk bell", "hotel concierge", "lễ tân hỗ trợ khách sạn"),
                w("boarding pass", "/ˈbɔːdɪŋ pɑːs/", "noun", "thẻ lên máy bay", "Scan your digital boarding pass at the security checkpoint.", "Quét thẻ lên máy bay điện tử tại cổng kiểm tra an ninh.", "smartphone qr boarding pass", "print a boarding pass", "in thẻ lên máy bay"),
                w("layover", "/ˈleɪəʊvər/", "noun", "thời gian quá cảnh chờ chuyến", "Use a three-hour layover in Singapore to stretch and hydrate.", "Tận dụng thời gian quá cảnh ba giờ tại Singapore để thư giãn và uống nước.", "airport lounge armchairs", "short layover", "thời gian quá cảnh ngắn"),
                w("reservation", "/ˌrezəˈveɪʃn/", "noun", "sự đặt chỗ trước", "Confirm your dinner reservation twenty-four hours in advance.", "Xác nhận đặt bàn ăn tối trước hai mươi bốn giờ.", "restaurant reserved sign", "confirm a reservation", "xác nhận đặt chỗ"),
                w("hospitality", "/ˌhɒspɪˈtæləti/", "noun", "ngành dịch vụ lưu trú; lòng hiếu khách", "Thoughtful hospitality turns first-time guests into loyal visitors.", "Sự hiếu khách chu đáo biến khách lần đầu thành khách quay lại thường xuyên.", "warm hotel welcome tea", "hospitality industry", "ngành dịch vụ lưu trú"),
                w("voucher", "/ˈvaʊtʃər/", "noun", "phiếu đổi dịch vụ / giảm giá", "Present your meal voucher at the airport bistro counter.", "Xuất trình phiếu ăn uống tại quầy nhà hàng sân bay.", "gift discount coupon", "dining voucher", "phiếu ăn uống"),
                w("departure", "/dɪˈpɑːtʃər/", "noun", "giờ khởi hành", "Check the departure monitor frequently in case gate numbers shift.", "Xem bảng khởi hành thường xuyên phòng khi đổi số cửa ra máy bay.", "airport departure board", "scheduled departure", "giờ khởi hành dự kiến"),
                w("reimburse", "/ˌriːɪmˈbɜːs/", "verb", "chi trả bồi hoàn vé", "The airline offered to reimburse meal expenses after the long delay.", "Hãng hàng không đề nghị hoàn tiền bữa ăn sau thời gian trễ kéo dài.", "travel receipt envelope", "reimburse travel costs", "hoàn chi phí đi lại"),
                w("shuttle", "/ˈʃʌtl/", "noun", "xe trung chuyển tuyến ngắn", "The airport shuttle departs every fifteen minutes outside Exit A.", "Xe trung chuyển sân bay khởi hành mười lăm phút một chuyến ngoài Cửa A.", "clean airport shuttle van", "airport shuttle bus", "xe buýt trung chuyển sân bay"),
                w("banquet", "/ˈbæŋkwɪt/", "noun", "tiệc chiêu đãi lớn", "Over two hundred partners attended the annual awards banquet.", "Hơn hai trăm đối tác tham dự tiệc chiêu đãi trao giải hằng năm.", "elegant dining hall", "annual awards banquet", "tiệc trao giải thường niên"),
                w("vacancy", "/ˈveɪkənsi/", "noun", "phòng trống; vị trí còn trống", "Call ahead during holiday weekends because beachfront hotels have zero vacancy.", "Gọi trước vào cuối tuần lễ vì khách sạn ven biển thường hết phòng trống.", "hotel keycard reception", "check room vacancy", "kiểm tra phòng trống"),
                w("luggage", "/ˈlʌɡɪdʒ/", "noun", "hành lý", "Attach clear contact tags to every piece of checked luggage.", "Gắn thẻ liên lạc rõ ràng lên từng kiện hành lý ký gửi.", "suitcase airport belt", "checked luggage", "hành lý ký gửi"),
                w("upgrade", "/ˈʌpɡreɪd/", "noun", "sự nâng hạng dịch vụ", "Frequent flyers sometimes receive a complimentary cabin upgrade.", "Hành khách bay thường xuyên đôi khi được nâng hạng khoang miễn phí.", "comfortable airplane seat", "cabin upgrade", "nâng hạng khoang bay"),
            ],
        },
    ],
}


def validate_and_finalize(existing_topics, existing_titles, packs):
    seen_topic_ids = set(existing_topics)
    seen_titles = set(existing_titles)
    total_words = 0

    for pack in packs:
        level = pack["level"]
        for topic in pack["topics"]:
            tid = topic["topicId"]
            title_key = topic["titleVi"].strip().lower()
            assert tid not in seen_topic_ids, f"Duplicate topicId across assets: {tid}"
            assert title_key not in seen_titles, f"Duplicate titleVi across assets: {topic['titleVi']}"
            seen_topic_ids.add(tid)
            seen_titles.add(title_key)
            topic["level"] = level
            words = topic["words"]
            assert 15 <= len(words) <= 20, f"Expected 15-20 words in {tid}, got {len(words)}"
            seen_words = set()
            for item in words:
                wkey = item["word"].strip().lower()
                assert wkey and wkey not in seen_words, f"Duplicate/empty word {wkey} in {tid}"
                seen_words.add(wkey)
                item["level"] = level
                item["topicId"] = tid
                for field in ("word", "phonetic", "partOfSpeech", "meaningVi", "exampleEn", "exampleVi", "level", "topicId", "imageQuery"):
                    assert str(item[field]).strip(), f"Empty {field} for {wkey} in {tid}"
                if level in ("B2", "C1", "C2", "IELTS", "TOEIC"):
                    assert str(item["collocation"]).strip(), f"Empty collocation for {wkey} in {tid}"
                    assert str(item["collocationVi"]).strip(), f"Empty collocationVi for {wkey} in {tid}"
                total_words += 1

    return seen_topic_ids, seen_titles, total_words


def main():
    a1_b1_data = json.loads(EXISTING_A1_B1_PATH.read_text(encoding="utf-8"))
    existing_topics = set()
    existing_titles = set()
    for pack in a1_b1_data["packs"]:
        for t in pack["topics"]:
            existing_topics.add(t["topicId"])
            existing_titles.add(t["titleVi"].strip().lower())

    files_to_write = [
        ("vocab_packs_b1_c2.json", B1_C2_PACKS),
        ("vocab_pack_ielts.json", [IELTS_PACK]),
        ("vocab_pack_toeic.json", [TOEIC_PACK]),
    ]

    for filename, packs in files_to_write:
        existing_topics, existing_titles, count = validate_and_finalize(existing_topics, existing_titles, packs)
        out_path = ASSETS_DIR / filename
        payload = {"version": 1, "packs": packs}
        out_path.write_text(json.dumps(payload, ensure_ascii=False, indent=2), encoding="utf-8")
        topic_count = sum(len(p["topics"]) for p in packs)
        print(f"Generated {out_path.name}: {topic_count} topics, {count} words.")

    print(f"Total unique built-in topics across all 4 JSON assets: {len(existing_topics)}")


if __name__ == "__main__":
    main()
