package com.framecraft.app.data

import com.framecraft.app.model.CompanyProfile
import com.framecraft.app.model.Customer
import com.framecraft.app.model.DocumentType
import com.framecraft.app.model.FrameFinish
import com.framecraft.app.model.GlazingType
import com.framecraft.app.model.HandleType
import com.framecraft.app.model.PricingCatalog
import com.framecraft.app.model.ProfileSystem
import com.framecraft.app.model.Project
import com.framecraft.app.model.ProjectStatus
import com.framecraft.app.model.SashCell
import com.framecraft.app.model.UnitCategory
import com.framecraft.app.model.WindowDesign
import com.framecraft.app.model.WindowShape
import com.framecraft.app.model.OpeningType
import kotlinx.serialization.Serializable

@Serializable
data class BackupPayload(
    val schemaVersion: Int = 1,
    val exportedAtEpochMs: Long = System.currentTimeMillis(),
    val companyProfile: CompanyProfile,
    val pricingCatalog: PricingCatalog,
    val customers: List<Customer>,
    val projects: List<Project>,
    val designs: List<WindowDesign>,
)

object SeedData {
    suspend fun populateIfEmpty(repo: FrameCraftRepository, forceReset: Boolean = false) {
        if (!forceReset && repo.hasCustomers()) return
        if (forceReset) repo.clearAllData()

        val now = System.currentTimeMillis()
        val day = 86_400_000L

        val c1 = repo.saveCustomer(
            Customer(
                name = "Horizon Residences Ltd.",
                phone = "+251 91 142 8830",
                email = "procurement@horizonresidences.example",
                address = "Bole Sub-City, Block 12",
                notes = "Prefers anthracite thermal break aluminum and double Low-E glazing.",
                createdAtEpochMs = now - 14 * day,
            )
        )
        val c2 = repo.saveCustomer(
            Customer(
                name = "Daniel & Hanna Bekele",
                phone = "+251 91 205 6419",
                email = "daniel.bekele@example.com",
                address = "Old Airport, Villa 27",
                notes = "Private residence renovation. Requires fly screens on all bedroom windows.",
                createdAtEpochMs = now - 9 * day,
            )
        )
        val c3 = repo.saveCustomer(
            Customer(
                name = "Entoto Roasters Studio",
                phone = "+251 11 662 4401",
                email = "build@entotoroasters.example",
                address = "Kazanchis Business District",
                notes = "Commercial café frontage — safety tempered glass and heavy-duty entry door.",
                createdAtEpochMs = now - 4 * day,
            )
        )

        val p1 = repo.saveProject(
            Project(
                customerId = c1,
                name = "Skyline Duplex — Phase 2",
                referenceCode = "FC-2026-101",
                buildingInfo = "Building B • Floors 3–5",
                status = ProjectStatus.CONTRACTED,
                documentType = DocumentType.CONTRACT,
                showPricesInPdf = true,
                discountPct = 4.0,
                profitMarginPct = 28.0,
                vatPct = 15.0,
                notes = "Final site measurements confirmed by installation supervisor.",
                createdAtEpochMs = now - 12 * day,
                updatedAtEpochMs = now - 1 * day,
            )
        )
        val p2 = repo.saveProject(
            Project(
                customerId = c2,
                name = "Villa Window Upgrade",
                referenceCode = "FC-2026-102",
                buildingInfo = "Main Villa & Guest House",
                status = ProjectStatus.QUOTED,
                documentType = DocumentType.QUOTATION,
                showPricesInPdf = true,
                discountPct = 0.0,
                profitMarginPct = 30.0,
                vatPct = 15.0,
                notes = "Quote requested for Golden Oak uPVC laminate finish with roller shutters.",
                createdAtEpochMs = now - 7 * day,
                updatedAtEpochMs = now - 2 * day,
            )
        )
        val p3 = repo.saveProject(
            Project(
                customerId = c3,
                name = "Café Storefront & Patio",
                referenceCode = "FC-2026-103",
                buildingInfo = "Ground Floor Retail",
                status = ProjectStatus.DRAFT,
                documentType = DocumentType.QUOTATION,
                showPricesInPdf = true,
                discountPct = 0.0,
                profitMarginPct = 32.0,
                vatPct = 15.0,
                notes = "Initial architectural concept — check municipal lintel clearance.",
                createdAtEpochMs = now - 3 * day,
                updatedAtEpochMs = now - 3 * 3600_000L,
            )
        )

        // Project 1 designs
        repo.saveDesign(
            WindowDesign(
                projectId = p1,
                name = "Living Room Panorama",
                locationLabel = "Floor 3–5 • South",
                category = UnitCategory.WINDOW,
                shape = WindowShape.RECTANGULAR,
                profileSystem = ProfileSystem.ALUMINUM_THERMAL,
                finish = FrameFinish.ANTHRACITE,
                glazing = GlazingType.DOUBLE_LOW_E,
                widthMm = 2400,
                heightMm = 1600,
                columns = 3,
                rows = 1,
                columnRatios = listOf(0.28f, 0.44f, 0.28f),
                rowRatios = listOf(1f),
                cells = listOf(
                    SashCell(0, 0, OpeningType.TILT_TURN_LEFT),
                    SashCell(0, 1, OpeningType.FIXED),
                    SashCell(0, 2, OpeningType.TILT_TURN_RIGHT),
                ),
                quantity = 3,
                hasFlyScreen = true,
                hasSill = true,
                handleType = HandleType.LOCKABLE,
                updatedAtEpochMs = now - 1 * day,
            )
        )
        repo.saveDesign(
            WindowDesign(
                projectId = p1,
                name = "Terrace Sliding Door",
                locationLabel = "Floor 3–5 • Balcony",
                category = UnitCategory.DOOR,
                shape = WindowShape.RECTANGULAR,
                profileSystem = ProfileSystem.ALUMINUM_THERMAL,
                finish = FrameFinish.ANTHRACITE,
                glazing = GlazingType.TEMPERED_6MM,
                widthMm = 2600,
                heightMm = 2250,
                columns = 2,
                rows = 1,
                columnRatios = listOf(0.5f, 0.5f),
                rowRatios = listOf(1f),
                cells = listOf(
                    SashCell(0, 0, OpeningType.SLIDE_RIGHT),
                    SashCell(0, 1, OpeningType.FIXED),
                ),
                quantity = 2,
                hasFlyScreen = true,
                hasSill = false,
                handleType = HandleType.KEYED_CYLINDER,
                updatedAtEpochMs = now - 2 * day,
            )
        )
        repo.saveDesign(
            WindowDesign(
                projectId = p1,
                name = "Bathroom Awning",
                locationLabel = "Master En-suite",
                category = UnitCategory.WINDOW,
                shape = WindowShape.RECTANGULAR,
                profileSystem = ProfileSystem.ALUMINUM_STD,
                finish = FrameFinish.ANTHRACITE,
                glazing = GlazingType.FROSTED_DOUBLE,
                widthMm = 800,
                heightMm = 1000,
                columns = 1,
                rows = 1,
                columnRatios = listOf(1f),
                rowRatios = listOf(1f),
                cells = listOf(SashCell(0, 0, OpeningType.TOP_HUNG)),
                quantity = 3,
                hasFlyScreen = true,
                hasSill = true,
                hasTrickleVent = true,
                updatedAtEpochMs = now - 2 * day,
            )
        )

        // Project 2 designs
        repo.saveDesign(
            WindowDesign(
                projectId = p2,
                name = "Stairwell Arched Feature",
                locationLabel = "Main Hall",
                category = UnitCategory.WINDOW,
                shape = WindowShape.ROUND_ARCH,
                profileSystem = ProfileSystem.UPVC_82,
                finish = FrameFinish.GOLDEN_OAK,
                glazing = GlazingType.TRIPLE_THERMAL,
                widthMm = 1300,
                heightMm = 2100,
                columns = 2,
                rows = 2,
                columnRatios = listOf(0.5f, 0.5f),
                rowRatios = listOf(0.32f, 0.68f),
                cells = listOf(
                    SashCell(0, 0, OpeningType.FIXED),
                    SashCell(0, 1, OpeningType.FIXED),
                    SashCell(1, 0, OpeningType.TURN_LEFT),
                    SashCell(1, 1, OpeningType.TURN_RIGHT),
                ),
                quantity = 1,
                hasSill = true,
                handleType = HandleType.STANDARD,
                updatedAtEpochMs = now - 2 * day,
            )
        )
        repo.saveDesign(
            WindowDesign(
                projectId = p2,
                name = "Bedroom Casement + Shutter",
                locationLabel = "Upper Bedrooms",
                category = UnitCategory.WINDOW,
                shape = WindowShape.RECTANGULAR,
                profileSystem = ProfileSystem.UPVC_70,
                finish = FrameFinish.GOLDEN_OAK,
                glazing = GlazingType.DOUBLE_LOW_E,
                widthMm = 1400,
                heightMm = 1500,
                columns = 2,
                rows = 1,
                columnRatios = listOf(0.5f, 0.5f),
                rowRatios = listOf(1f),
                cells = listOf(
                    SashCell(0, 0, OpeningType.TILT_TURN_LEFT),
                    SashCell(0, 1, OpeningType.TURN_RIGHT),
                ),
                quantity = 4,
                hasFlyScreen = true,
                hasRollerShutter = true,
                hasSill = true,
                handleType = HandleType.LOCKABLE,
                updatedAtEpochMs = now - 3 * day,
            )
        )
        repo.saveDesign(
            WindowDesign(
                projectId = p2,
                name = "Garden French Door",
                locationLabel = "Dining Patio",
                category = UnitCategory.DOOR,
                shape = WindowShape.SEGMENTAL_ARCH,
                profileSystem = ProfileSystem.UPVC_82,
                finish = FrameFinish.GOLDEN_OAK,
                glazing = GlazingType.DOUBLE_LOW_E,
                widthMm = 1600,
                heightMm = 2300,
                columns = 2,
                rows = 1,
                columnRatios = listOf(0.5f, 0.5f),
                rowRatios = listOf(1f),
                cells = listOf(
                    SashCell(0, 0, OpeningType.DOOR_SINGLE_LEFT),
                    SashCell(0, 1, OpeningType.DOOR_SINGLE_RIGHT),
                ),
                quantity = 1,
                hasSill = false,
                handleType = HandleType.KEYED_CYLINDER,
                updatedAtEpochMs = now - 4 * day,
            )
        )

        // Project 3 designs
        repo.saveDesign(
            WindowDesign(
                projectId = p3,
                name = "Storefront Entry Door",
                locationLabel = "Street Entrance",
                category = UnitCategory.DOOR,
                shape = WindowShape.RECTANGULAR,
                profileSystem = ProfileSystem.ALUMINUM_THERMAL,
                finish = FrameFinish.JET_BLACK,
                glazing = GlazingType.TEMPERED_6MM,
                widthMm = 1900,
                heightMm = 2500,
                columns = 2,
                rows = 2,
                columnRatios = listOf(0.58f, 0.42f),
                rowRatios = listOf(0.22f, 0.78f),
                cells = listOf(
                    SashCell(0, 0, OpeningType.FIXED),
                    SashCell(0, 1, OpeningType.FIXED),
                    SashCell(1, 0, OpeningType.DOOR_FRENCH),
                    SashCell(1, 1, OpeningType.FIXED),
                ),
                quantity = 1,
                hasSill = false,
                handleType = HandleType.KEYED_CYLINDER,
                updatedAtEpochMs = now - 3 * 3600_000L,
            )
        )
        repo.saveDesign(
            WindowDesign(
                projectId = p3,
                name = "Gable Loft Trapezoid",
                locationLabel = "Mezzanine East",
                category = UnitCategory.WINDOW,
                shape = WindowShape.TRAPEZOID,
                profileSystem = ProfileSystem.ALUMINUM_THERMAL,
                finish = FrameFinish.JET_BLACK,
                glazing = GlazingType.TEMPERED_6MM,
                widthMm = 2100,
                heightMm = 1850,
                slopeLeftHeightMm = 1150,
                columns = 2,
                rows = 1,
                columnRatios = listOf(0.5f, 0.5f),
                rowRatios = listOf(1f),
                cells = listOf(
                    SashCell(0, 0, OpeningType.FIXED),
                    SashCell(0, 1, OpeningType.TURN_RIGHT),
                ),
                quantity = 2,
                hasSill = true,
                updatedAtEpochMs = now - 4 * 3600_000L,
            )
        )
    }
}
