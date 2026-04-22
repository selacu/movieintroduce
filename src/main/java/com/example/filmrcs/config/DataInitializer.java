package com.example.filmrcs.config;

import com.example.filmrcs.entity.Cinema;
import com.example.filmrcs.entity.Movie;
import com.example.filmrcs.entity.Showtime;
import com.example.filmrcs.service.CinemaService;
import com.example.filmrcs.service.MovieService;
import com.example.filmrcs.service.ShowtimeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final MovieService movieService;
    private final CinemaService cinemaService;
    private final ShowtimeService showtimeService;

    @Autowired
    public DataInitializer(MovieService movieService, CinemaService cinemaService, ShowtimeService showtimeService) {
        this.movieService = movieService;
        this.cinemaService = cinemaService;
        this.showtimeService = showtimeService;
    }

    @Override
    public void run(String... args) {
        if (movieService.countMovies() == 0) {
            List<Movie> movies = new ArrayList<>();
            movies.addAll(createLatestMovies());
            movies.addAll(createHotMovies());
            movieService.saveAllMovies(movies);
            System.out.println("已初始化 " + movies.size() + " 部电影数据");
        }

        if (cinemaService.countCinemas() == 0) {
            List<Cinema> cinemas = createCinemas();
            cinemaService.saveAllCinemas(cinemas);
            System.out.println("已初始化 " + cinemas.size() + " 家影院数据");

            List<Movie> allMovies = movieService.getLatestMovies();
            List<Showtime> showtimes = createShowtimes(allMovies, cinemas);
            showtimeService.saveAllShowtimes(showtimes);
            System.out.println("已初始化 " + showtimes.size() + " 条排片数据");
        }
    }

    private List<Cinema> createCinemas() {
        List<Cinema> cinemas = new ArrayList<>();

        String[] names = {
            "万达影城（市中心店）", "CGV影城（万达广场店）", "中影国际影城（国贸店）",
            "金逸影城（大悦城店）", "大地影院（华联店）", "星美国际影城（时代广场店）",
            "百老汇影城（万象城店）", "保利国际影城（星光天地店）"
        };

        String[] addresses = {
            "北京市朝阳区建国路88号万达广场", "北京市海淀区中关村大街19号新中关购物中心",
            "北京市西城区西单北大街133号", "北京市东城区崇文门外大街18号国瑞城",
            "北京市丰台区丰台北路18号", "北京市朝阳区建国路87号",
            "北京市朝阳区建国路89号", "北京市朝阳区建国路91号"
        };

        String[] phones = {
            "010-12345678", "010-23456789", "010-34567890", "010-45678901",
            "010-56789012", "010-67890123", "010-78901234", "010-89012345"
        };

        String[] descriptions = {
            "豪华IMAX厅，4K激光放映，舒适座椅", "杜比全景声，豪华VIP厅，情侣座",
            "位于市中心，交通便利，最新设备", "IMAX 3D，VIP休息室，美食广场",
            "经济实惠，优质服务，舒适观影体验", "豪华座椅，杜比音效，巨幕放映",
            "高端影院，VIP服务，美食餐饮", "激光IMAX，4K杜比，豪华VIP体验"
        };

        for (int i = 0; i < 8; i++) {
            Cinema cinema = new Cinema();
            cinema.setName(names[i]);
            cinema.setAddress(addresses[i]);
            cinema.setPhone(phones[i]);
            cinema.setDescription(descriptions[i]);
            cinema.setTotalHalls(6 + (i % 4));
            cinemas.add(cinema);
        }

        return cinemas;
    }

    private List<Showtime> createShowtimes(List<Movie> movies, List<Cinema> cinemas) {
        List<Showtime> showtimes = new ArrayList<>();
        LocalDate today = LocalDate.now();

        LocalTime[] startTimes = {
            LocalTime.of(9, 30), LocalTime.of(11, 0), LocalTime.of(12, 30),
            LocalTime.of(14, 0), LocalTime.of(15, 30), LocalTime.of(17, 0),
            LocalTime.of(18, 30), LocalTime.of(20, 0), LocalTime.of(21, 30),
            LocalTime.of(23, 0)
        };

        String[] hallNames = {
            "1号激光厅", "2号IMAX厅", "3号杜比全景声厅",
            "4号VIP厅", "5号普通厅", "6号情侣厅"
        };

        String[] languages = {"国语", "英语", "原版"};
        String[] dimensions = {"2D", "3D", "IMAX 3D"};
        double[] basePrices = {35.0, 45.0, 50.0, 55.0, 60.0, 65.0, 70.0, 80.0, 90.0, 100.0};

        for (int movieIdx = 0; movieIdx < Math.min(10, movies.size()); movieIdx++) {
            Movie movie = movies.get(movieIdx);

            for (int dayOffset = 0; dayOffset < 7; dayOffset++) {
                LocalDate date = today.plusDays(dayOffset);

                for (int cinemaIdx = 0; cinemaIdx < Math.min(4, cinemas.size()); cinemaIdx++) {
                    Cinema cinema = cinemas.get(cinemaIdx);

                    int showCount = 4 + (movieIdx + cinemaIdx) % 4;
                    for (int s = 0; s < showCount; s++) {
                        Showtime showtime = new Showtime();
                        showtime.setMovie(movie);
                        showtime.setCinema(cinema);
                        showtime.setDate(date);
                        showtime.setStartTime(startTimes[(s + movieIdx + cinemaIdx) % startTimes.length]);
                        showtime.setEndTime(showtime.getStartTime().plusMinutes(movie.getDuration()));
                        showtime.setHallName(hallNames[(s + movieIdx) % hallNames.length]);
                        showtime.setPrice(basePrices[(movieIdx + cinemaIdx + dayOffset) % basePrices.length]);
                        showtime.setTotalSeats(100);
                        showtime.setAvailableSeats(70 + (int)(Math.random() * 30));
                        showtime.setLanguage(languages[(movieIdx + dayOffset) % languages.length]);
                        showtime.setDimension(dimensions[(cinemaIdx + s) % dimensions.length]);

                        showtimes.add(showtime);
                    }
                }
            }
        }

        return showtimes;
    }

    private List<Movie> createLatestMovies() {
        List<Movie> movies = new ArrayList<>();
        
        String[] titles = {
            "星际穿越2：终极边缘", "沙丘3：预言终结", "奥本海默2：量子风暴", "芭比2：梦幻重启",
            "奥本海默：幕后故事", "碟中谍8：终极清算", "速度与激情11", "蜘蛛侠：穿越多元宇宙2",
            "哥斯拉大战金刚2：新帝国", "功夫熊猫5", "冰雪奇缘3", "玩具总动员5",
            "复仇者联盟5：秘密战争", "蝙蝠侠：黑暗骑士归来", "超人：遗产", "神奇女侠3",
            "闪电侠：闪点悖论", "海王2：失落的王国", "黑亚当2", "雷霆沙赞3"
        };

        String[] descriptions = {
            "在遥远的未来，人类面临着前所未有的生存危机。一队勇敢的宇航员踏上了穿越虫洞的旅程，寻找人类新的家园。",
            "保罗·厄崔迪必须面对他的命运，领导弗雷曼人对抗哈克南家族，同时应对来自宇宙各方的威胁。",
            "探索原子弹之父罗伯特·奥本海默的内心世界，以及他在创造人类历史上最具毁灭性武器时所面临的道德困境。",
            "芭比和肯从梦幻世界来到现实世界，展开了一场关于自我发现和女性力量的奇幻冒险。",
            "深入了解奥本海默教授的生平，从他的学术生涯到领导曼哈顿计划的艰辛历程。",
            "伊森·亨特和他的IMF团队必须面对他们迄今为止最危险的任务，阻止一个全球性的威胁。",
            "多米尼克·托雷托和他的家人面临着来自过去的敌人，一场关乎生死的极速之战即将展开。",
            "迈尔斯·莫拉莱斯继续他的蜘蛛侠冒险，穿越多元宇宙，面对更强大的敌人。",
            "哥斯拉和金刚这两个地球最强的守护者，必须联手对抗来自地心世界的神秘威胁。",
            "阿宝再次踏上冒险之旅，这次他将面对更强大的敌人，同时探索自己的身世之谜。",
            "艾莎和安娜发现了关于北境魔法的更多秘密，一场新的冒险正在等待着她们。",
            "伍迪和巴斯光年迎来了新的挑战，当一个新玩具来到安迪的房间，一切都开始改变。",
            "地球最强英雄们必须再次集结，面对来自多元宇宙的威胁，这将是他们最艰难的一战。",
            "退休的布鲁斯·韦恩必须再次披上斗篷，保护哥谭市免受新的威胁。",
            "克拉克·肯特必须接受自己的命运，成为地球的守护者，同时面对来自氪星的过去。",
            "戴安娜·普林斯必须面对来自天堂岛的古老威胁，同时守护人类世界。",
            "巴里·艾伦意外改变了时间线，导致世界陷入混乱，他必须修复这一切。",
            "亚瑟·库里必须探索亚特兰蒂斯的失落王国，同时面对来自深海的威胁。",
            "特斯-亚当必须学会控制自己的力量，同时面对来自远古的敌人。",
            "比利·巴特森和他的家人必须再次变身，面对更强大的魔法威胁。"
        };

        String[] directors = {
            "克里斯托弗·诺兰", "丹尼斯·维伦纽瓦", "克里斯托弗·诺兰", "格蕾塔·葛韦格",
            "克里斯托弗·诺兰", "克里斯托夫·麦奎里", "路易斯·莱特里尔", "乔伊姆·多斯·桑托斯",
            "亚当·温加德", "迈克·米切尔", "克里斯·巴克", "乔什·库雷",
            "罗素兄弟", "马特·里夫斯", "詹姆斯·古恩", "派蒂·杰金斯",
            "安德斯·穆斯切蒂", "温子仁", "佐米·希尔拉", "大卫·F·桑德伯格"
        };

        String[] genres = {
            "科幻/冒险", "科幻/史诗", "传记/剧情", "喜剧/奇幻",
            "纪录片/传记", "动作/冒险", "动作/犯罪", "动画/冒险",
            "科幻/动作", "动画/喜剧", "动画/奇幻", "动画/冒险",
            "科幻/动作", "动作/犯罪", "科幻/动作", "动作/奇幻",
            "科幻/动作", "奇幻/动作", "科幻/动作", "奇幻/喜剧"
        };

        for (int i = 0; i < 20; i++) {
            Movie movie = new Movie();
            movie.setTitle(titles[i]);
            movie.setDescription(descriptions[i]);
            movie.setImageUrl("https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=" + 
                java.net.URLEncoder.encode("movie poster " + titles[i].split("：")[0] + " cinematic epic", java.nio.charset.StandardCharsets.UTF_8) + 
                "&image_size=landscape_16_9");
            movie.setReleaseDate(LocalDate.of(2024 + i / 5, (i % 12) + 1, (i % 28) + 1));
            movie.setDirector(directors[i]);
            movie.setActors("主演" + (i + 1) + ", 主演" + (i + 2) + ", 主演" + (i + 3));
            movie.setGenre(genres[i]);
            movie.setDuration(120 + (i * 5));
            movie.setRating(7.0 + (i * 0.1));
            movie.setIsHot(false);
            movies.add(movie);
        }
        
        return movies;
    }

    private List<Movie> createHotMovies() {
        List<Movie> movies = new ArrayList<>();
        
        String[] titles = {
            "复仇者联盟4：终局之战", "阿凡达：水之道", "泰坦尼克号", "星球大战：天行者崛起",
            "复仇者联盟3：无限战争", "侏罗纪世界", "狮子王", "复仇者联盟",
            "速度与激情7", "冰雪奇缘2", "蜘蛛侠：英雄无归", "复仇者联盟2：奥创纪元",
            "黑豹", "哈利波特与死亡圣器(下)", "星球大战：原力觉醒", "侏罗纪世界2",
            "冰雪奇缘", "美女与野兽", "超人总动员2", "海王"
        };

        String[] descriptions = {
            "在灭霸打了响指之后，复仇者们必须承担起拯救世界的重任。这是他们的终局之战，不成功便成仁。",
            "杰克·萨利重返潘多拉，与奈蒂莉团聚，同时面对来自人类的新威胁。一场保卫家园的战争即将打响。",
            "在1912年的泰坦尼克号上，一个贫穷的艺术家和一个富有的少女坠入爱河。他们的爱情故事成为了永恒的经典。",
            "蕾伊必须面对她的命运，而凯洛·伦则在光明与黑暗之间挣扎。天行者传奇迎来最终章。",
            "灭霸即将收集所有无限宝石，复仇者们必须团结一切可以团结的力量，阻止他毁灭半个宇宙。",
            "侏罗纪公园重新开放，成为了一个成功的主题公园。但当一头基因改造的恐龙逃脱时，一切都陷入了混乱。",
            "辛巴是狮子王国的未来国王，但当他的叔叔谋杀了他的父亲并篡夺了王位后，辛巴必须踏上复仇之路。",
            "当洛基带领外星军队入侵地球时，神盾局必须召集一群超级英雄来保卫地球。复仇者联盟，集结！",
            "多米尼克·托雷托和他的团队必须面对他们最危险的敌人——戴克·肖，他要为他弟弟的死复仇。",
            "艾莎必须面对她的过去，而安娜则必须拯救她的姐姐和王国。一场关于自我发现和姐妹情谊的冒险。",
            "蜘蛛侠的身份被曝光，他必须面对前所未有的挑战。当多元宇宙被打开时，一切都变得更加复杂。",
            "托尼·斯塔克创造了人工智能奥创，希望它能保护世界。但奥创却认为人类是威胁，复仇者们必须阻止它。",
            "特查拉必须承担起瓦坎达国王的责任，同时面对来自过去的敌人。一场关于王国和荣誉的战争。",
            "哈利·波特必须找到并摧毁伏地魔的剩余魂器，这是击败黑魔王的唯一方法。",
            "当第一秩序崛起时，一个新的英雄出现了。蕾伊必须找到卢克·天行者，帮助抵抗组织对抗第一秩序。",
            "克莱尔和欧文必须返回努布拉岛，拯救那里的恐龙免受火山爆发的威胁。但他们发现了一个更大的阴谋。",
            "安娜必须踏上旅程，找到她的姐姐艾莎，解除她对王国的冰雪诅咒。一场关于真爱和自我接纳的冒险。",
            "贝儿为了拯救她的父亲，自愿被野兽囚禁在城堡中。但她逐渐发现，野兽的外表下隐藏着一颗温柔的心。",
            "超能先生和弹力女超人必须平衡家庭生活和拯救世界的责任。当一个新的威胁出现时，他们的家人必须团结起来。",
            "亚瑟·库里必须接受自己的命运，成为亚特兰蒂斯的国王，同时阻止一场海底战争的爆发。"
        };

        String[] directors = {
            "安东尼·罗素/乔·罗素", "詹姆斯·卡梅隆", "詹姆斯·卡梅隆", "J·J·艾布拉姆斯",
            "安东尼·罗素/乔·罗素", "科林·特莱沃若", "乔恩·费儒", "乔斯·韦登",
            "温子仁", "克里斯·巴克/珍妮弗·李", "乔恩·沃茨", "乔斯·韦登",
            "瑞恩·库格勒", "大卫·叶茨", "J·J·艾布拉姆斯", "J·A·巴亚纳",
            "克里斯·巴克/珍妮弗·李", "比尔·康顿", "布拉德·伯德", "温子仁"
        };

        String[] genres = {
            "科幻/动作", "科幻/冒险", "爱情/剧情", "科幻/冒险",
            "科幻/动作", "科幻/冒险", "动画/冒险", "科幻/动作",
            "动作/犯罪", "动画/奇幻", "科幻/动作", "科幻/动作",
            "科幻/动作", "奇幻/冒险", "科幻/冒险", "科幻/冒险",
            "动画/奇幻", "奇幻/爱情", "动画/动作", "奇幻/动作"
        };

        for (int i = 0; i < 20; i++) {
            Movie movie = new Movie();
            movie.setTitle(titles[i]);
            movie.setDescription(descriptions[i]);
            movie.setImageUrl("https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=" + 
                java.net.URLEncoder.encode("movie poster " + titles[i].split("：")[0] + " blockbuster epic", java.nio.charset.StandardCharsets.UTF_8) + 
                "&image_size=landscape_16_9");
            movie.setReleaseDate(LocalDate.of(2000 + i, (i % 12) + 1, (i % 28) + 1));
            movie.setDirector(directors[i]);
            movie.setActors("主演" + (i + 10) + ", 主演" + (i + 11) + ", 主演" + (i + 12));
            movie.setGenre(genres[i]);
            movie.setDuration(130 + (i * 3));
            movie.setRating(8.5 - (i * 0.05));
            movie.setIsHot(true);
            movies.add(movie);
        }
        
        return movies;
    }
}
