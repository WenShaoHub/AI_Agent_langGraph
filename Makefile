.PHONY: help build up down logs restart clean

help:
	@echo "可用命令:"
	@echo "  make build    - 构建所有Docker镜像"
	@echo "  make up       - 启动所有服务"
	@echo "  make down     - 停止所有服务"
	@echo "  make logs     - 查看所有服务日志"
	@echo "  make restart  - 重启所有服务"
	@echo "  make clean    - 清理所有容器和卷"

build:
	docker-compose build

up:
	docker-compose up -d

down:
	docker-compose down

logs:
	docker-compose logs -f

restart:
	docker-compose restart

clean:
	docker-compose down -v
	docker system prune -f
