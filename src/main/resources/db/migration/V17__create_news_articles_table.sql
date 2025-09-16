-- =================================================================
-- Migration V17: Create news_articles table in public schema
-- Description: Creates the news articles table for public content system
-- Author: NexusCore Development Team
-- Date: 2025-01-01
-- =================================================================

-- Create news_articles table in public schema
CREATE TABLE IF NOT EXISTS public.news_articles (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    title VARCHAR(200) NOT NULL,
    content TEXT NOT NULL,
    summary TEXT,
    featured_image_url VARCHAR(500),
    author VARCHAR(100),
    is_featured BOOLEAN NOT NULL DEFAULT FALSE,
    is_published BOOLEAN NOT NULL DEFAULT FALSE,
    published_at TIMESTAMP WITH TIME ZONE,
    slug VARCHAR(200) UNIQUE,
    view_count INTEGER NOT NULL DEFAULT 0,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    tags JSONB DEFAULT '[]'::jsonb,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Create indexes for performance
CREATE INDEX idx_news_published_date ON public.news_articles (is_published, published_at);
CREATE INDEX idx_news_featured ON public.news_articles (is_featured);
CREATE UNIQUE INDEX idx_news_slug ON public.news_articles (slug);
CREATE INDEX idx_news_view_count ON public.news_articles (view_count);
CREATE INDEX idx_news_published_featured_date ON public.news_articles (is_published, is_featured, published_at);

-- Create trigger for updated_at
CREATE TRIGGER update_news_articles_updated_at 
    BEFORE UPDATE ON public.news_articles 
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- Add check constraints
ALTER TABLE public.news_articles ADD CONSTRAINT chk_news_title_not_empty 
    CHECK (length(trim(title)) > 0);

ALTER TABLE public.news_articles ADD CONSTRAINT chk_news_content_not_empty 
    CHECK (length(trim(content)) > 0);

ALTER TABLE public.news_articles ADD CONSTRAINT chk_news_view_count_positive 
    CHECK (view_count >= 0);

ALTER TABLE public.news_articles ADD CONSTRAINT chk_news_slug_format 
    CHECK (slug IS NULL OR slug ~ '^[a-z0-9-]+$');

ALTER TABLE public.news_articles ADD CONSTRAINT chk_news_published_at_consistency 
    CHECK ((is_published = TRUE AND published_at IS NOT NULL) OR 
           (is_published = FALSE AND published_at IS NULL));

-- Comments for documentation
COMMENT ON TABLE public.news_articles IS 'News articles for public content system';
COMMENT ON COLUMN public.news_articles.id IS 'Primary key UUID for article';
COMMENT ON COLUMN public.news_articles.title IS 'Article title (max 200 chars)';
COMMENT ON COLUMN public.news_articles.content IS 'Full article content';
COMMENT ON COLUMN public.news_articles.summary IS 'Article summary or excerpt';
COMMENT ON COLUMN public.news_articles.featured_image_url IS 'URL of featured image';
COMMENT ON COLUMN public.news_articles.author IS 'Article author name';
COMMENT ON COLUMN public.news_articles.is_featured IS 'Whether article is featured';
COMMENT ON COLUMN public.news_articles.is_published IS 'Whether article is published';
COMMENT ON COLUMN public.news_articles.published_at IS 'Publication timestamp';
COMMENT ON COLUMN public.news_articles.slug IS 'URL-friendly article slug';
COMMENT ON COLUMN public.news_articles.view_count IS 'Number of article views';
COMMENT ON COLUMN public.news_articles.is_active IS 'Whether article is active';
COMMENT ON COLUMN public.news_articles.tags IS 'Article tags as JSON array';
COMMENT ON COLUMN public.news_articles.created_at IS 'Article creation timestamp';
COMMENT ON COLUMN public.news_articles.updated_at IS 'Article last update timestamp';

-- Insert sample news articles for testing
INSERT INTO public.news_articles (
    title, 
    content, 
    summary, 
    author, 
    is_featured, 
    is_published, 
    published_at, 
    slug, 
    tags
) VALUES 
(
    'Bienvenidos a NexusCore Académico',
    'NexusCore Académico es una plataforma integral diseñada para modernizar la gestión educativa en Colombia. Nuestra solución ofrece herramientas avanzadas para la administración de colegios, gestión de estudiantes, y seguimiento académico, todo en una interfaz intuitiva y fácil de usar.

Con NexusCore Académico, las instituciones educativas pueden:
- Gestionar información de estudiantes de manera eficiente
- Realizar seguimiento académico detallado
- Administrar múltiples sedes y campus
- Generar reportes y estadísticas en tiempo real
- Mantener comunicación efectiva con padres de familia

Estamos comprometidos con la excelencia educativa y la innovación tecnológica para apoyar el desarrollo de la educación en Colombia.',
    'Descubre las características principales de NexusCore Académico, la plataforma que está transformando la gestión educativa en Colombia.',
    'Equipo NexusCore',
    true,
    true,
    CURRENT_TIMESTAMP,
    'bienvenidos-nexuscore-academico',
    '["bienvenida", "plataforma", "educacion"]'::jsonb
),
(
    'Nuevas Funcionalidades en el Sistema',
    'Hemos lanzado una serie de mejoras significativas en NexusCore Académico que mejorarán la experiencia de usuarios y administradores:

1. **Dashboard Mejorado**: Nueva interfaz más intuitiva con métricas en tiempo real
2. **Gestión de Sedes**: Herramientas avanzadas para administrar múltiples campus
3. **Reportes Personalizados**: Generación de reportes adaptados a las necesidades de cada institución
4. **Integración con Sistemas Externos**: APIs para conectar con otros sistemas educativos
5. **Notificaciones Push**: Sistema de alertas para mantener a todos informados

Estas actualizaciones reflejan nuestro compromiso continuo con la innovación y la mejora de la experiencia del usuario.',
    'Conoce las últimas mejoras y funcionalidades que hemos implementado en NexusCore Académico.',
    'Equipo de Desarrollo',
    true,
    true,
    CURRENT_TIMESTAMP - INTERVAL '2 days',
    'nuevas-funcionalidades-sistema',
    '["actualizaciones", "funcionalidades", "mejoras"]'::jsonb
),
(
    'Guía de Implementación para Nuevos Usuarios',
    'Si eres nuevo en NexusCore Académico, esta guía te ayudará a comenzar:

**Configuración Inicial:**
1. Configura tu perfil de institución
2. Establece tus sedes y campus
3. Define los niveles académicos
4. Configura los grados y secciones

**Gestión de Estudiantes:**
- Registro masivo de estudiantes
- Asignación a grados y secciones
- Seguimiento de información personal
- Historial académico

**Herramientas Administrativas:**
- Generación de reportes
- Configuración de usuarios
- Gestión de permisos
- Monitoreo del sistema

Para obtener soporte adicional, contacta a nuestro equipo de atención al cliente.',
    'Una guía completa para nuevos usuarios que se unen a la plataforma NexusCore Académico.',
    'Equipo de Soporte',
    false,
    true,
    CURRENT_TIMESTAMP - INTERVAL '5 days',
    'guia-implementacion-nuevos-usuarios',
    '["guia", "implementacion", "nuevos-usuarios", "soporte"]'::jsonb
),
(
    'Mejores Prácticas para la Gestión Educativa',
    'La gestión educativa efectiva requiere de estrategias probadas y herramientas adecuadas. En NexusCore Académico, hemos identificado las mejores prácticas que pueden ayudar a las instituciones a optimizar sus procesos:

**Organización de Datos:**
- Mantén la información de estudiantes actualizada
- Utiliza códigos consistentes para identificación
- Establece procesos claros para el registro de datos

**Comunicación Efectiva:**
- Implementa canales de comunicación claros
- Establece protocolos para notificaciones importantes
- Mantén a padres y estudiantes informados

**Análisis y Reportes:**
- Revisa regularmente las métricas del sistema
- Genera reportes periódicos para toma de decisiones
- Utiliza los datos para identificar áreas de mejora

**Capacitación Continua:**
- Proporciona entrenamiento regular al personal
- Mantén actualizada la documentación
- Fomenta el uso efectivo de las herramientas disponibles',
    'Descubre las mejores prácticas para optimizar la gestión educativa con NexusCore Académico.',
    'Equipo de Consultoría',
    false,
    true,
    CURRENT_TIMESTAMP - INTERVAL '7 days',
    'mejores-practicas-gestion-educativa',
    '["mejores-practicas", "gestion", "educacion", "optimizacion"]'::jsonb
),
(
    'Actualización de Seguridad del Sistema',
    'La seguridad de los datos es una prioridad fundamental en NexusCore Académico. Hemos implementado las siguientes mejoras de seguridad:

**Autenticación Mejorada:**
- Implementación de autenticación de dos factores (2FA)
- Políticas de contraseñas más robustas
- Sesiones seguras con expiración automática

**Protección de Datos:**
- Encriptación de datos sensibles
- Copias de seguridad automáticas
- Monitoreo continuo de accesos

**Cumplimiento Normativo:**
- Adherencia a estándares de protección de datos
- Auditorías regulares de seguridad
- Reportes de cumplimiento

Estas medidas garantizan que la información de tu institución esté protegida con los más altos estándares de seguridad.',
    'Conoce las mejoras de seguridad implementadas para proteger la información de tu institución.',
    'Equipo de Seguridad',
    false,
    true,
    CURRENT_TIMESTAMP - INTERVAL '10 days',
    'actualizacion-seguridad-sistema',
    '["seguridad", "proteccion-datos", "autenticacion", "cumplimiento"]'::jsonb
);
