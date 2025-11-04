use axum::{
    extract::{Path, State},
    http::StatusCode,
    response::{IntoResponse, Json},
    routing::{get, post},
    Router,
};
use chrono::Utc;
use log::{debug, error, info, warn};
use rusqlite::{params, Connection, Result as SqliteResult};
use serde::{Deserialize, Serialize};
use std::sync::{Arc, Mutex};
use tower_http::cors::CorsLayer;

#[derive(Debug, Serialize, Deserialize)]
struct User {
    id: String,
    username: String,
    height: Option<f64>, // 身高（厘米）
    created_at: String,
}

#[derive(Debug, Serialize, Deserialize)]
struct WeightRecord {
    id: String,
    user_id: String,
    weight: f64, // 体重（公斤）
    recorded_at: String,
}

#[derive(Debug, Serialize, Deserialize)]
struct Couple {
    id: String,
    user1_id: String,
    user2_id: String,
    code: String, // 口令码
    created_at: String,
}

#[derive(Debug, Deserialize)]
struct CreateUserRequest {
    username: String,
    height: Option<f64>,
}

#[derive(Debug, Deserialize)]
struct CreateCoupleRequest {
    code: String,
    user_id: String,
}

#[derive(Debug, Deserialize)]
struct AddWeightRequest {
    user_id: String,
    weight: f64,
}

#[derive(Debug, Serialize)]
struct ApiResponse<T> {
    success: bool,
    data: Option<T>,
    message: Option<String>,
}

#[derive(Clone)]
struct AppState {
    db: Arc<Mutex<Connection>>,
}

fn init_db() -> SqliteResult<Connection> {
    debug!("正在打开数据库连接...");
    let conn = Connection::open("lose_weight.db")?;
    debug!("数据库连接成功");

    // 创建用户表
    debug!("创建用户表...");
    conn.execute(
        "CREATE TABLE IF NOT EXISTS users (
            id TEXT PRIMARY KEY,
            username TEXT NOT NULL,
            height REAL,
            created_at TEXT NOT NULL
        )",
        [],
    )?;
    debug!("用户表创建成功");

    // 创建体重记录表
    debug!("创建体重记录表...");
    conn.execute(
        "CREATE TABLE IF NOT EXISTS weight_records (
            id TEXT PRIMARY KEY,
            user_id TEXT NOT NULL,
            weight REAL NOT NULL,
            recorded_at TEXT NOT NULL,
            FOREIGN KEY (user_id) REFERENCES users(id)
        )",
        [],
    )?;
    debug!("体重记录表创建成功");

    // 创建情侣关系表
    debug!("创建情侣关系表...");
    conn.execute(
        "CREATE TABLE IF NOT EXISTS couples (
            id TEXT PRIMARY KEY,
            user1_id TEXT NOT NULL,
            user2_id TEXT,
            code TEXT NOT NULL UNIQUE,
            created_at TEXT NOT NULL,
            FOREIGN KEY (user1_id) REFERENCES users(id),
            FOREIGN KEY (user2_id) REFERENCES users(id)
        )",
        [],
    )?;
    debug!("情侣关系表创建成功");

    // 创建索引
    debug!("创建索引...");
    conn.execute(
        "CREATE INDEX IF NOT EXISTS idx_weight_records_user_id ON weight_records(user_id)",
        [],
    )?;
    conn.execute(
        "CREATE INDEX IF NOT EXISTS idx_weight_records_recorded_at ON weight_records(recorded_at)",
        [],
    )?;
    debug!("索引创建成功");

    Ok(conn)
}

// 生成随机口令码
fn generate_code() -> String {
    use rand::Rng;
    let mut rng = rand::thread_rng();
    format!("{:06}", rng.gen_range(100000..999999))
}

// 创建用户
async fn create_user(
    State(state): State<AppState>,
    Json(payload): Json<CreateUserRequest>,
) -> impl IntoResponse {
    info!("创建用户请求: username={}", payload.username);
    let user_id = uuid::Uuid::new_v4().to_string();
    let now = Utc::now().to_rfc3339();

    let db = state.db.lock().unwrap();
    match db.execute(
        "INSERT INTO users (id, username, height, created_at) VALUES (?1, ?2, ?3, ?4)",
        params![user_id, payload.username, payload.height, now],
    ) {
        Ok(_) => {
            info!(
                "用户创建成功: id={}, username={}",
                user_id, payload.username
            );
            let user = User {
                id: user_id,
                username: payload.username,
                height: payload.height,
                created_at: now,
            };
            (
                StatusCode::OK,
                Json(ApiResponse {
                    success: true,
                    data: Some(user),
                    message: None,
                }),
            )
                .into_response()
        }
        Err(e) => {
            error!("创建用户失败: username={}, error={:?}", payload.username, e);
            (
                StatusCode::INTERNAL_SERVER_ERROR,
                Json(ApiResponse::<User> {
                    success: false,
                    data: None,
                    message: Some("创建用户失败".to_string()),
                }),
            )
                .into_response()
        }
    }
}

// 获取用户信息
async fn get_user(State(state): State<AppState>, Path(user_id): Path<String>) -> impl IntoResponse {
    debug!("获取用户信息: user_id={}", user_id);
    let db = state.db.lock().unwrap();
    match db.query_row(
        "SELECT id, username, height, created_at FROM users WHERE id = ?1",
        params![user_id],
        |row| {
            Ok(User {
                id: row.get(0)?,
                username: row.get(1)?,
                height: row.get(2)?,
                created_at: row.get(3)?,
            })
        },
    ) {
        Ok(user) => {
            debug!("用户查询成功: user_id={}", user_id);
            (
                StatusCode::OK,
                Json(ApiResponse {
                    success: true,
                    data: Some(user),
                    message: None,
                }),
            )
                .into_response()
        }
        Err(_) => {
            warn!("用户不存在: user_id={}", user_id);
            (
                StatusCode::NOT_FOUND,
                Json(ApiResponse::<User> {
                    success: false,
                    data: None,
                    message: Some("用户不存在".to_string()),
                }),
            )
                .into_response()
        }
    }
}

// 创建情侣关系（第一个用户创建口令码）
async fn create_couple_code(
    State(state): State<AppState>,
    Json(payload): Json<CreateCoupleRequest>,
) -> impl IntoResponse {
    info!("创建口令码请求: user_id={}", payload.user_id);
    let db = state.db.lock().unwrap();

    // 检查用户是否存在
    let user_exists: bool = match db.query_row(
        "SELECT EXISTS(SELECT 1 FROM users WHERE id = ?1)",
        params![payload.user_id],
        |row| row.get(0),
    ) {
        Ok(exists) => exists,
        Err(_) => {
            return (
                StatusCode::INTERNAL_SERVER_ERROR,
                Json(ApiResponse::<Couple> {
                    success: false,
                    data: None,
                    message: Some("数据库错误".to_string()),
                }),
            )
                .into_response();
        }
    };

    if !user_exists {
        return (
            StatusCode::OK,
            Json(ApiResponse::<Couple> {
                success: false,
                data: None,
                message: Some("用户不存在".to_string()),
            }),
        )
            .into_response();
    }

    // 检查用户是否已经有情侣关系
    let has_couple: bool = match db.query_row(
        "SELECT EXISTS(SELECT 1 FROM couples WHERE user1_id = ?1 OR user2_id = ?1)",
        params![payload.user_id],
        |row| row.get(0),
    ) {
        Ok(has) => has,
        Err(_) => {
            return (
                StatusCode::INTERNAL_SERVER_ERROR,
                Json(ApiResponse::<Couple> {
                    success: false,
                    data: None,
                    message: Some("数据库错误".to_string()),
                }),
            )
                .into_response();
        }
    };

    if has_couple {
        return (
            StatusCode::OK,
            Json(ApiResponse::<Couple> {
                success: false,
                data: None,
                message: Some("用户已有情侣关系".to_string()),
            }),
        )
            .into_response();
    }

    let couple_id = uuid::Uuid::new_v4().to_string();
    let code = generate_code();
    let now = Utc::now().to_rfc3339();

    match db.execute(
        "INSERT INTO couples (id, user1_id, user2_id, code, created_at) VALUES (?1, ?2, NULL, ?3, ?4)",
        params![couple_id, payload.user_id, code, now],
    ) {
        Ok(_) => {
            info!("口令码创建成功: user_id={}, code={}", payload.user_id, code);
            let couple = Couple {
                id: couple_id,
                user1_id: payload.user_id,
                user2_id: "".to_string(),
                code,
                created_at: now,
            };
            (StatusCode::OK, Json(ApiResponse {
                success: true,
                data: Some(couple),
                message: None,
            })).into_response()
        }
        Err(e) => {
            error!("创建口令码失败: user_id={}, error={:?}", payload.user_id, e);
            (StatusCode::INTERNAL_SERVER_ERROR, Json(ApiResponse::<Couple> {
                success: false,
                data: None,
                message: Some("创建失败".to_string()),
            })).into_response()
        }
    }
}

// 加入情侣关系（第二个用户输入口令码）
async fn join_couple(
    State(state): State<AppState>,
    Json(payload): Json<CreateCoupleRequest>,
) -> impl IntoResponse {
    info!(
        "加入情侣关系请求: user_id={}, code={}",
        payload.user_id, payload.code
    );
    let db = state.db.lock().unwrap();

    // 检查用户是否存在
    let user_exists: bool = match db.query_row(
        "SELECT EXISTS(SELECT 1 FROM users WHERE id = ?1)",
        params![payload.user_id],
        |row| row.get(0),
    ) {
        Ok(exists) => exists,
        Err(_) => {
            return (
                StatusCode::INTERNAL_SERVER_ERROR,
                Json(ApiResponse::<Couple> {
                    success: false,
                    data: None,
                    message: Some("数据库错误".to_string()),
                }),
            )
                .into_response();
        }
    };

    if !user_exists {
        return (
            StatusCode::OK,
            Json(ApiResponse::<Couple> {
                success: false,
                data: None,
                message: Some("用户不存在".to_string()),
            }),
        )
            .into_response();
    }

    // 检查用户是否已经有情侣关系
    let has_couple: bool = match db.query_row(
        "SELECT EXISTS(SELECT 1 FROM couples WHERE user1_id = ?1 OR user2_id = ?1)",
        params![payload.user_id],
        |row| row.get(0),
    ) {
        Ok(has) => has,
        Err(_) => {
            return (
                StatusCode::INTERNAL_SERVER_ERROR,
                Json(ApiResponse::<Couple> {
                    success: false,
                    data: None,
                    message: Some("数据库错误".to_string()),
                }),
            )
                .into_response();
        }
    };

    if has_couple {
        return (
            StatusCode::OK,
            Json(ApiResponse::<Couple> {
                success: false,
                data: None,
                message: Some("用户已有情侣关系".to_string()),
            }),
        )
            .into_response();
    }

    // 查找匹配的口令码
    let couple: SqliteResult<Couple> = db.query_row(
        "SELECT id, user1_id, user2_id, code, created_at FROM couples WHERE code = ?1 AND user2_id IS NULL",
        params![payload.code],
        |row| {
            Ok(Couple {
                id: row.get(0)?,
                user1_id: row.get(1)?,
                user2_id: row.get(2).unwrap_or("".to_string()),
                code: row.get(3)?,
                created_at: row.get(4)?,
            })
        },
    );

    match couple {
        Ok(mut couple) => {
            // 不能和自己配对
            if couple.user1_id == payload.user_id {
                return (
                    StatusCode::OK,
                    Json(ApiResponse::<Couple> {
                        success: false,
                        data: None,
                        message: Some("不能和自己配对".to_string()),
                    }),
                )
                    .into_response();
            }

            // 更新情侣关系
            match db.execute(
                "UPDATE couples SET user2_id = ?1 WHERE id = ?2",
                params![payload.user_id, couple.id],
            ) {
                Ok(_) => {
                    let user2_id = payload.user_id.clone();
                    couple.user2_id = user2_id.clone();
                    info!(
                        "情侣关系创建成功: user1_id={}, user2_id={}, code={}",
                        couple.user1_id, user2_id, payload.code
                    );
                    (
                        StatusCode::OK,
                        Json(ApiResponse {
                            success: true,
                            data: Some(couple),
                            message: None,
                        }),
                    )
                        .into_response()
                }
                Err(e) => {
                    error!("更新情侣关系失败: code={}, error={:?}", payload.code, e);
                    (
                        StatusCode::INTERNAL_SERVER_ERROR,
                        Json(ApiResponse::<Couple> {
                            success: false,
                            data: None,
                            message: Some("更新失败".to_string()),
                        }),
                    )
                        .into_response()
                }
            }
        }
        Err(_) => (
            StatusCode::OK,
            Json(ApiResponse::<Couple> {
                success: false,
                data: None,
                message: Some("口令码无效或已被使用".to_string()),
            }),
        )
            .into_response(),
    }
}

// 获取情侣关系
async fn get_couple(
    State(state): State<AppState>,
    Path(user_id): Path<String>,
) -> impl IntoResponse {
    let db = state.db.lock().unwrap();
    match db.query_row(
        "SELECT id, user1_id, user2_id, code, created_at FROM couples WHERE user1_id = ?1 OR user2_id = ?1",
        params![user_id],
        |row| {
            Ok(Couple {
                id: row.get(0)?,
                user1_id: row.get(1)?,
                user2_id: row.get(2)?,
                code: row.get(3)?,
                created_at: row.get(4)?,
            })
        },
    ) {
        Ok(couple) => (StatusCode::OK, Json(ApiResponse {
            success: true,
            data: Some(couple),
            message: None,
        })).into_response(),
        Err(_) => (StatusCode::NOT_FOUND, Json(ApiResponse::<Couple> {
            success: false,
            data: None,
            message: Some("未找到情侣关系".to_string()),
        })).into_response(),
    }
}

// 添加体重记录
async fn add_weight(
    State(state): State<AppState>,
    Json(payload): Json<AddWeightRequest>,
) -> impl IntoResponse {
    info!(
        "添加体重记录: user_id={}, weight={}kg",
        payload.user_id, payload.weight
    );
    let record_id = uuid::Uuid::new_v4().to_string();
    let now = Utc::now().to_rfc3339();

    let db = state.db.lock().unwrap();
    match db.execute(
        "INSERT INTO weight_records (id, user_id, weight, recorded_at) VALUES (?1, ?2, ?3, ?4)",
        params![record_id, payload.user_id, payload.weight, now],
    ) {
        Ok(_) => {
            info!(
                "体重记录添加成功: user_id={}, weight={}kg, record_id={}",
                payload.user_id, payload.weight, record_id
            );
            let record = WeightRecord {
                id: record_id,
                user_id: payload.user_id,
                weight: payload.weight,
                recorded_at: now,
            };
            (
                StatusCode::OK,
                Json(ApiResponse {
                    success: true,
                    data: Some(record),
                    message: None,
                }),
            )
                .into_response()
        }
        Err(e) => {
            error!(
                "添加体重记录失败: user_id={}, weight={}kg, error={:?}",
                payload.user_id, payload.weight, e
            );
            (
                StatusCode::INTERNAL_SERVER_ERROR,
                Json(ApiResponse::<WeightRecord> {
                    success: false,
                    data: None,
                    message: Some("添加失败".to_string()),
                }),
            )
                .into_response()
        }
    }
}

// 获取用户的体重记录
async fn get_weight_records(
    State(state): State<AppState>,
    Path(user_id): Path<String>,
) -> impl IntoResponse {
    debug!("获取体重记录: user_id={}", user_id);
    let db = state.db.lock().unwrap();
    let mut stmt = match db.prepare(
        "SELECT id, user_id, weight, recorded_at FROM weight_records WHERE user_id = ?1 ORDER BY recorded_at DESC",
    ) {
        Ok(stmt) => stmt,
        Err(_) => {
            return (StatusCode::INTERNAL_SERVER_ERROR, Json(ApiResponse::<Vec<WeightRecord>> {
                success: false,
                data: None,
                message: Some("数据库错误".to_string()),
            })).into_response();
        }
    };

    let records: SqliteResult<Vec<WeightRecord>> = stmt
        .query_map(params![user_id], |row| {
            Ok(WeightRecord {
                id: row.get(0)?,
                user_id: row.get(1)?,
                weight: row.get(2)?,
                recorded_at: row.get(3)?,
            })
        })
        .and_then(|mapped_rows| {
            Ok(mapped_rows
                .collect::<SqliteResult<Vec<_>>>()?
                .into_iter()
                .collect())
        });

    match records {
        Ok(records) => {
            debug!(
                "查询体重记录成功: user_id={}, count={}",
                user_id,
                records.len()
            );
            (
                StatusCode::OK,
                Json(ApiResponse {
                    success: true,
                    data: Some(records),
                    message: None,
                }),
            )
                .into_response()
        }
        Err(e) => {
            error!("查询体重记录失败: user_id={}, error={:?}", user_id, e);
            (
                StatusCode::INTERNAL_SERVER_ERROR,
                Json(ApiResponse::<Vec<WeightRecord>> {
                    success: false,
                    data: None,
                    message: Some("查询失败".to_string()),
                }),
            )
                .into_response()
        }
    }
}

// 获取情侣的ID
async fn get_partner_id(
    State(state): State<AppState>,
    Path(user_id): Path<String>,
) -> impl IntoResponse {
    let db = state.db.lock().unwrap();
    match db.query_row(
        "SELECT user1_id, user2_id FROM couples WHERE user1_id = ?1 OR user2_id = ?1",
        params![user_id],
        |row| {
            let user1_id: String = row.get(0)?;
            let user2_id: String = row.get(1)?;
            if user1_id == user_id {
                Ok(user2_id)
            } else {
                Ok(user1_id)
            }
        },
    ) {
        Ok(partner_id) => (
            StatusCode::OK,
            Json(ApiResponse {
                success: true,
                data: Some(partner_id),
                message: None,
            }),
        )
            .into_response(),
        Err(_) => (
            StatusCode::NOT_FOUND,
            Json(ApiResponse::<String> {
                success: false,
                data: None,
                message: Some("未找到情侣关系".to_string()),
            }),
        )
            .into_response(),
    }
}

#[tokio::main]
async fn main() -> SqliteResult<()> {
    // 初始化日志
    env_logger::Builder::from_env(env_logger::Env::default().default_filter_or("info"))
        .format_timestamp_secs()
        .format_module_path(false)
        .format_target(false)
        .init();

    info!("正在初始化数据库...");
    let db = init_db()?;
    info!("数据库初始化成功");

    let app_state = AppState {
        db: Arc::new(Mutex::new(db)),
    };

    let app = Router::new()
        .route("/api/users", post(create_user))
        .route("/api/users/:user_id", get(get_user))
        .route("/api/couples/code", post(create_couple_code))
        .route("/api/couples/join", post(join_couple))
        .route("/api/couples/:user_id", get(get_couple))
        .route("/api/couples/:user_id/partner", get(get_partner_id))
        .route("/api/weights", post(add_weight))
        .route("/api/weights/:user_id", get(get_weight_records))
        .layer(CorsLayer::permissive())
        .with_state(app_state);

    let listener = tokio::net::TcpListener::bind("0.0.0.0:3000").await.unwrap();
    info!("服务器运行在 http://0.0.0.0:3000");
    info!("等待请求...");
    axum::serve(listener, app).await.unwrap();

    Ok(())
}
